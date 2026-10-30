package com.qms.modules.document.service;

import com.qms.common.audit.AuditAction;
import com.qms.common.audit.AuditService;
import com.qms.common.exception.BusinessException;
import com.qms.common.exception.NotFoundException;
import com.qms.modules.document.dto.ApplicabilityRequest;
import com.qms.modules.document.dto.DocumentRequest;
import com.qms.modules.document.dto.RevisionRequest;
import com.qms.modules.document.entity.Document;
import com.qms.modules.document.entity.DocumentApplicability;
import com.qms.modules.document.entity.DocumentRevision;
import com.qms.modules.document.repository.DocumentApplicabilityRepository;
import com.qms.modules.document.repository.DocumentRepository;
import com.qms.modules.document.repository.DocumentRevisionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 문서관리(DMS) 서비스. 버전/적용성/승인 상태 전이.
 */
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentRevisionRepository revisionRepository;
    private final DocumentApplicabilityRepository applicabilityRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public Page<Document> list(String keyword, Pageable pageable) {
        return (keyword == null || keyword.isBlank())
                ? documentRepository.findAll(pageable)
                : documentRepository.findByTitleContainingIgnoreCaseOrDocCodeContainingIgnoreCase(
                keyword, keyword, pageable);
    }

    @Transactional
    public Document create(DocumentRequest req) {
        if (documentRepository.existsByDocCode(req.docCode())) {
            throw new BusinessException("DUP_DOC", "이미 존재하는 문서번호입니다: " + req.docCode());
        }
        Document d = new Document();
        d.setDocCode(req.docCode());
        d.setTitle(req.title());
        d.setDocType(req.docType());
        d.setOwner(req.owner());
        Document saved = documentRepository.save(d);
        auditService.record("Document", saved.getId(), AuditAction.CREATE,
                "문서 등록", null, saved.getDocCode());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<DocumentRevision> listRevisions(Long documentId) {
        return revisionRepository.findByDocumentIdOrderByRevIndexDesc(documentId);
    }

    @Transactional
    public DocumentRevision createRevision(RevisionRequest req) {
        Document doc = documentRepository.findById(req.documentId())
                .orElseThrow(() -> new NotFoundException("문서를 찾을 수 없습니다: " + req.documentId()));
        if (revisionRepository.existsByDocumentIdAndRevision(req.documentId(), req.revision())) {
            throw new BusinessException("DUP_REV", "이미 존재하는 리비전입니다: " + req.revision());
        }
        int nextIndex = revisionRepository.findByDocumentIdOrderByRevIndexDesc(req.documentId())
                .stream().mapToInt(DocumentRevision::getRevIndex).max().orElse(0) + 1;

        DocumentRevision rev = new DocumentRevision();
        rev.setDocument(doc);
        rev.setRevision(req.revision());
        rev.setRevIndex(nextIndex);
        rev.setStatus(DocumentStatus.DRAFT);
        rev.setSummary(req.summary());
        rev.setFilePath(req.filePath());
        rev.setChangeReason(req.changeReason());
        rev.setEffectiveFrom(req.effectiveFrom());
        DocumentRevision saved = revisionRepository.save(rev);
        auditService.record("DocumentRevision", saved.getId(), AuditAction.CREATE,
                req.changeReason(), null, "rev=" + saved.getRevision());
        return saved;
    }

    /**
     * 상태 전이(승인 워크플로). 규칙 위반 시 예외.
     * 승인/반려 기록은 Audit 에 보존(덮어쓰기 금지).
     */
    @Transactional
    public DocumentRevision transit(Long revisionId, String toStatus, String comment) {
        DocumentRevision rev = revisionRepository.findById(revisionId)
                .orElseThrow(() -> new NotFoundException("리비전을 찾을 수 없습니다: " + revisionId));
        String from = rev.getStatus();
        if (!DocumentStatus.canTransit(from, toStatus)) {
            throw new BusinessException("INVALID_TRANSITION",
                    "허용되지 않는 상태 전이: " + from + " -> " + toStatus);
        }
        rev.setStatus(toStatus);
        DocumentRevision saved = revisionRepository.save(rev);

        AuditAction action = switch (toStatus) {
            case DocumentStatus.APPROVED -> AuditAction.APPROVE;
            case DocumentStatus.DRAFT -> AuditAction.REJECT;
            default -> AuditAction.TRANSITION;
        };
        auditService.record("DocumentRevision", revisionId, action,
                comment, from, toStatus);
        return saved;
    }

    @Transactional
    public DocumentApplicability addApplicability(ApplicabilityRequest req) {
        revisionRepository.findById(req.documentRevisionId())
                .orElseThrow(() -> new NotFoundException("리비전을 찾을 수 없습니다: " + req.documentRevisionId()));
        DocumentApplicability app = new DocumentApplicability();
        app.setDocumentRevisionId(req.documentRevisionId());
        app.setCustomerPartId(req.customerPartId());
        app.setPartRevisionId(req.partRevisionId());
        app.setNote(req.note());
        DocumentApplicability saved = applicabilityRepository.save(app);
        auditService.record("DocumentApplicability", saved.getId(), AuditAction.CREATE,
                "적용성 등록", null, req);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<DocumentApplicability> applicabilityOfRevision(Long revisionId) {
        return applicabilityRepository.findByDocumentRevisionId(revisionId);
    }

    /** 특정 품번에 영향을 주는 문서 조회(변경 영향 분석 지원). */
    @Transactional(readOnly = true)
    public List<DocumentApplicability> documentsForPart(Long customerPartId) {
        return applicabilityRepository.findByCustomerPartId(customerPartId);
    }
}
