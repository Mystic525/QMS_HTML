package com.qms.modules.change.service;

import com.qms.common.audit.AuditAction;
import com.qms.common.audit.AuditService;
import com.qms.common.exception.BusinessException;
import com.qms.common.exception.NotFoundException;
import com.qms.common.security.SecurityUtil;
import com.qms.modules.change.dto.*;
import com.qms.modules.change.entity.ChangeEvent;
import com.qms.modules.change.entity.ChangeTransition;
import com.qms.modules.change.entity.Effectivity;
import com.qms.modules.change.repository.ChangeEventRepository;
import com.qms.modules.change.repository.ChangeTransitionRepository;
import com.qms.modules.change.repository.EffectivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * 변경관리 Workflow 서비스.
 * 요청 -> 분류 -> 영향평가 -> PPAP판정 -> 승인 -> Effectivity -> 배포 -> 검증 -> 종료.
 * 모든 전이는 ChangeTransition + Audit 에 이력 보존.
 */
@Service
@RequiredArgsConstructor
public class ChangeService {

    private final ChangeEventRepository changeRepository;
    private final ChangeTransitionRepository transitionRepository;
    private final EffectivityRepository effectivityRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public Page<ChangeEvent> list(String status, Pageable pageable) {
        return (status == null || status.isBlank())
                ? changeRepository.findAll(pageable)
                : changeRepository.findByStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public ChangeEvent get(Long id) {
        return find(id);
    }

    @Transactional
    public ChangeEvent create(ChangeRequest req) {
        if (changeRepository.existsByChangeNo(req.changeNo())) {
            throw new BusinessException("DUP_CHANGE", "이미 존재하는 변경번호입니다: " + req.changeNo());
        }
        ChangeEvent ce = new ChangeEvent();
        ce.setChangeNo(req.changeNo());
        ce.setChangeType(req.changeType());
        ce.setTitle(req.title());
        ce.setDescription(req.description());
        ce.setProductId(req.productId());
        ce.setStatus(ChangeStatus.REQUESTED);
        ce.setRequestedBy(SecurityUtil.currentUsername());
        ChangeEvent saved = changeRepository.save(ce);
        recordTransition(saved.getId(), null, ChangeStatus.REQUESTED, "변경 요청 생성");
        auditService.record("ChangeEvent", saved.getId(), AuditAction.CREATE,
                "변경 요청", null, saved.getChangeNo());
        return saved;
    }

    /** 영향평가 입력(IMPACT_ASSESSED 단계 데이터). */
    @Transactional
    public ChangeEvent assessImpact(Long id, ImpactRequest req) {
        ChangeEvent ce = find(id);
        ce.setChangePattern(req.changePattern());
        ce.setImpactDocument(req.impactDocument());
        ce.setImpactProcess(req.impactProcess());
        ce.setImpactFmea(req.impactFmea());
        ce.setImpactControlPlan(req.impactControlPlan());
        ce.setImpactInspection(req.impactInspection());
        ce.setUpdatedAt(Instant.now());
        ChangeEvent saved = changeRepository.save(ce);
        auditService.record("ChangeEvent", id, AuditAction.UPDATE,
                "영향평가 입력", null, req);
        return saved;
    }

    /** PPAP/ISIR/PPA 필요성 판정. */
    @Transactional
    public ChangeEvent decidePpap(Long id, PpapDecisionRequest req) {
        ChangeEvent ce = find(id);
        ce.setRequiresPpap(req.requiresPpap());
        ce.setRequiresIsir(req.requiresIsir());
        ce.setRequiresPpa(req.requiresPpa());
        ce.setUpdatedAt(Instant.now());
        ChangeEvent saved = changeRepository.save(ce);
        auditService.record("ChangeEvent", id, AuditAction.UPDATE,
                "PPAP/ISIR/PPA 판정", null, req);
        return saved;
    }

    /** 상태 전이(Workflow). 규칙 위반 시 예외. */
    @Transactional
    public ChangeEvent transit(Long id, String toStatus, String comment) {
        ChangeEvent ce = find(id);
        String from = ce.getStatus();
        if (!ChangeStatus.canTransit(from, toStatus)) {
            throw new BusinessException("INVALID_TRANSITION",
                    "허용되지 않는 상태 전이: " + from + " -> " + toStatus);
        }
        ce.setStatus(toStatus);
        ce.setUpdatedAt(Instant.now());
        if (ChangeStatus.CLOSED.equals(toStatus) || ChangeStatus.REJECTED.equals(toStatus)) {
            ce.setClosedAt(Instant.now());
        }
        ChangeEvent saved = changeRepository.save(ce);
        recordTransition(id, from, toStatus, comment);

        AuditAction action = switch (toStatus) {
            case ChangeStatus.APPROVED -> AuditAction.APPROVE;
            case ChangeStatus.REJECTED -> AuditAction.REJECT;
            default -> AuditAction.TRANSITION;
        };
        auditService.record("ChangeEvent", id, action, comment, from, toStatus);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ChangeTransition> history(Long id) {
        return transitionRepository.findByChangeEventIdOrderByOccurredAtAsc(id);
    }

    /** Effectivity 등록. 승인(APPROVED) 이후에만 허용. */
    @Transactional
    public Effectivity addEffectivity(Long id, EffectivityRequest req) {
        ChangeEvent ce = find(id);
        if (!List.of(ChangeStatus.APPROVED, ChangeStatus.EFFECTIVE,
                ChangeStatus.DISTRIBUTED, ChangeStatus.VERIFYING).contains(ce.getStatus())) {
            throw new BusinessException("NOT_APPROVED",
                    "승인 이후에만 Effectivity 를 등록할 수 있습니다. 현재: " + ce.getStatus());
        }
        Effectivity eff = new Effectivity();
        eff.setChangeEventId(id);
        eff.setEffectiveDate(req.effectiveDate());
        eff.setPlant(req.plant());
        eff.setLine(req.line());
        eff.setLotNo(req.lotNo());
        eff.setSerialFrom(req.serialFrom());
        eff.setSerialTo(req.serialTo());
        eff.setNote(req.note());
        Effectivity saved = effectivityRepository.save(eff);
        auditService.record("Effectivity", saved.getId(), AuditAction.CREATE,
                "Effectivity 등록", null, req);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Effectivity> effectivities(Long id) {
        return effectivityRepository.findByChangeEventId(id);
    }

    private void recordTransition(Long changeId, String from, String to, String comment) {
        ChangeTransition t = new ChangeTransition();
        t.setChangeEventId(changeId);
        t.setFromStatus(from);
        t.setToStatus(to);
        t.setActor(SecurityUtil.currentUsername());
        t.setComment(comment);
        transitionRepository.save(t);
    }

    private ChangeEvent find(Long id) {
        return changeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("변경을 찾을 수 없습니다: " + id));
    }
}
