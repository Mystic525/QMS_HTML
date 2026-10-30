package com.qms.modules.masterdata.service;

import com.qms.common.audit.AuditAction;
import com.qms.common.audit.AuditService;
import com.qms.common.exception.BusinessException;
import com.qms.common.exception.NotFoundException;
import com.qms.modules.masterdata.dto.*;
import com.qms.modules.masterdata.entity.*;
import com.qms.modules.masterdata.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 기준정보/품번/Rev/PartRelation 도메인 서비스 (Phase 2 Core).
 * 모든 쓰기 작업은 AuditService 로 변경 이력을 남긴다.
 */
@Service
@RequiredArgsConstructor
public class MasterDataService {

    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final CustomerPartRepository customerPartRepository;
    private final PartRevisionRepository partRevisionRepository;
    private final PartRelationRepository partRelationRepository;
    private final AuditService auditService;

    // ---------------- Product ----------------

    @Transactional(readOnly = true)
    public Page<ProductResponse> listProducts(String keyword, Pageable pageable) {
        Page<Product> page = (keyword == null || keyword.isBlank())
                ? productRepository.findAll(pageable)
                : productRepository.findByNameContainingIgnoreCaseOrInternalCodeContainingIgnoreCase(
                keyword, keyword, pageable);
        return page.map(ProductResponse::from);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        return ProductResponse.from(findProduct(id));
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest req) {
        if (productRepository.existsByInternalCode(req.internalCode())) {
            throw new BusinessException("DUP_CODE", "이미 존재하는 내부코드입니다: " + req.internalCode());
        }
        Product p = new Product();
        p.setInternalCode(req.internalCode());
        p.setName(req.name());
        p.setCategory(req.category());
        p.setDescription(req.description());
        Product saved = productRepository.save(p);
        auditService.record("Product", saved.getId(), AuditAction.CREATE,
                "제품 등록", null, ProductResponse.from(saved));
        return ProductResponse.from(saved);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest req, String reason) {
        Product p = findProduct(id);
        ProductResponse before = ProductResponse.from(p);
        // internalCode 는 불변(내부 영구 ID 원칙) - 변경 요청 무시
        p.setName(req.name());
        p.setCategory(req.category());
        p.setDescription(req.description());
        Product saved = productRepository.save(p);
        auditService.record("Product", id, AuditAction.UPDATE,
                reason, before, ProductResponse.from(saved));
        return ProductResponse.from(saved);
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("제품을 찾을 수 없습니다: " + id));
    }

    // ---------------- CustomerPart (패턴 D) ----------------

    @Transactional(readOnly = true)
    public List<CustomerPart> listCustomerParts(Long productId) {
        return customerPartRepository.findByProductId(productId);
    }

    @Transactional
    public CustomerPart createCustomerPart(CustomerPartRequest req) {
        Product product = findProduct(req.productId());
        Customer customer = customerRepository.findById(req.customerId())
                .orElseThrow(() -> new NotFoundException("고객을 찾을 수 없습니다: " + req.customerId()));
        if (customerPartRepository.existsByCustomerIdAndCustomerPartNo(
                req.customerId(), req.customerPartNo())) {
            throw new BusinessException("DUP_PART", "이미 존재하는 고객 품번입니다: " + req.customerPartNo());
        }
        CustomerPart cp = new CustomerPart();
        cp.setProduct(product);
        cp.setCustomer(customer);
        cp.setCustomerPartNo(req.customerPartNo());
        cp.setCustomerPartName(req.customerPartName());
        CustomerPart saved = customerPartRepository.save(cp);
        auditService.record("CustomerPart", saved.getId(), AuditAction.CREATE,
                "고객 품번 매핑", null, summary(saved));
        return saved;
    }

    // ---------------- PartRevision (패턴 A / C) ----------------

    @Transactional(readOnly = true)
    public List<PartRevision> listRevisions(Long customerPartId) {
        return partRevisionRepository.findByCustomerPartIdOrderByRevIndexDesc(customerPartId);
    }

    @Transactional
    public PartRevision createRevision(PartRevisionRequest req) {
        CustomerPart cp = customerPartRepository.findById(req.customerPartId())
                .orElseThrow(() -> new NotFoundException("고객 품번을 찾을 수 없습니다: " + req.customerPartId()));
        if (partRevisionRepository.existsByCustomerPartIdAndRevision(
                req.customerPartId(), req.revision())) {
            throw new BusinessException("DUP_REV", "이미 존재하는 Rev 입니다: " + req.revision());
        }
        int nextIndex = partRevisionRepository
                .findByCustomerPartIdOrderByRevIndexDesc(req.customerPartId())
                .stream().mapToInt(PartRevision::getRevIndex).max().orElse(0) + 1;

        PartRevision rev = new PartRevision();
        rev.setCustomerPart(cp);
        rev.setRevision(req.revision());
        rev.setRevIndex(nextIndex);
        rev.setChangeReason(req.changeReason());
        rev.setEffectiveFrom(req.effectiveFrom());
        PartRevision saved = partRevisionRepository.save(rev);
        auditService.record("PartRevision", saved.getId(), AuditAction.CREATE,
                req.changeReason(), null,
                "rev=" + saved.getRevision() + " idx=" + saved.getRevIndex());
        return saved;
    }

    // ---------------- PartRelation (패턴 B) ----------------

    /**
     * 구품번<->신품번 관계 생성.
     * 원칙: 과거 데이터를 무조건 복사하지 않는다. 원본 이력 보존, 승계 여부만 기록.
     */
    @Transactional
    public PartRelation createRelation(PartRelationRequest req) {
        CustomerPart pred = customerPartRepository.findById(req.predecessorPartId())
                .orElseThrow(() -> new NotFoundException("구 품번을 찾을 수 없습니다: " + req.predecessorPartId()));
        CustomerPart succ = customerPartRepository.findById(req.successorPartId())
                .orElseThrow(() -> new NotFoundException("신 품번을 찾을 수 없습니다: " + req.successorPartId()));
        if (pred.getId().equals(succ.getId())) {
            throw new BusinessException("INVALID_RELATION", "구/신 품번이 동일할 수 없습니다.");
        }
        PartRelation rel = new PartRelation();
        rel.setPredecessorPart(pred);
        rel.setSuccessorPart(succ);
        rel.setRelationType(req.relationType() == null ? "SUPERSEDE" : req.relationType());
        rel.setChangeBasis(req.changeBasis());
        rel.setInheritDocument(req.inheritDocument());
        rel.setInheritProcess(req.inheritProcess());
        rel.setInheritFmea(req.inheritFmea());
        rel.setInheritControlPlan(req.inheritControlPlan());
        rel.setInheritInspection(req.inheritInspection());
        rel.setApplicabilityNote(req.applicabilityNote());
        PartRelation saved = partRelationRepository.save(rel);
        auditService.record("PartRelation", saved.getId(), AuditAction.CREATE,
                req.changeBasis(), null,
                "pred=" + pred.getId() + " succ=" + succ.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<PartRelation> relationsOf(Long customerPartId) {
        List<PartRelation> result = partRelationRepository.findByPredecessorPartId(customerPartId);
        result.addAll(partRelationRepository.findBySuccessorPartId(customerPartId));
        return result;
    }

    private Object summary(CustomerPart cp) {
        return "productId=" + cp.getProduct().getId()
                + " customerId=" + cp.getCustomer().getId()
                + " partNo=" + cp.getCustomerPartNo();
    }
}
