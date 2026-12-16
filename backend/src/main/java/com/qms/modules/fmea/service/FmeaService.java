package com.qms.modules.fmea.service;

import com.qms.common.audit.AuditAction;
import com.qms.common.audit.AuditService;
import com.qms.common.exception.BusinessException;
import com.qms.common.exception.NotFoundException;
import com.qms.common.workflow.WorkflowStatus;
import com.qms.modules.fmea.dto.FmeaItemRequest;
import com.qms.modules.fmea.dto.FmeaRequest;
import com.qms.modules.fmea.entity.Fmea;
import com.qms.modules.fmea.entity.FmeaItem;
import com.qms.modules.fmea.repository.FmeaItemRepository;
import com.qms.modules.fmea.repository.FmeaRepository;
import com.qms.modules.processflow.entity.ProcessStep;
import com.qms.modules.processflow.repository.ProcessStepRepository;
import com.qms.modules.processflow.repository.ProcessVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * PFMEA 서비스. (Phase 3 Quality Loop)
 * ProcessVersion 단위로 Fmea 버전을 관리하고, 각 항목(FmeaItem)은 ProcessStep 을 FK 로 참조한다.
 * RPN(위험우선순위) 은 서버에서 계산하여 저장(클라이언트 값 신뢰 안함).
 */
@Service
@RequiredArgsConstructor
public class FmeaService {

    private final FmeaRepository fmeaRepository;
    private final FmeaItemRepository itemRepository;
    private final ProcessVersionRepository processVersionRepository;
    private final ProcessStepRepository processStepRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<Fmea> listByProcessVersion(Long processVersionId) {
        return fmeaRepository.findByProcessVersionIdOrderByRevIndexDesc(processVersionId);
    }

    @Transactional
    public Fmea create(FmeaRequest req) {
        if (!processVersionRepository.existsById(req.processVersionId())) {
            throw new NotFoundException("공정흐름도 버전을 찾을 수 없습니다: " + req.processVersionId());
        }
        if (fmeaRepository.existsByProcessVersionIdAndVersion(req.processVersionId(), req.version())) {
            throw new BusinessException("DUP_VERSION", "이미 존재하는 FMEA 버전입니다: " + req.version());
        }
        int nextIndex = fmeaRepository.findByProcessVersionIdOrderByRevIndexDesc(req.processVersionId())
                .stream().mapToInt(Fmea::getRevIndex).max().orElse(0) + 1;

        Fmea f = new Fmea();
        f.setProcessVersionId(req.processVersionId());
        f.setVersion(req.version());
        f.setRevIndex(nextIndex);
        f.setStatus(WorkflowStatus.DRAFT);
        f.setChangeReason(req.changeReason());
        Fmea saved = fmeaRepository.save(f);
        auditService.record("Fmea", saved.getId(), AuditAction.CREATE,
                req.changeReason(), null, "version=" + saved.getVersion());
        return saved;
    }

    @Transactional
    public Fmea transit(Long id, String toStatus, String comment) {
        Fmea f = findFmea(id);
        String from = f.getStatus();
        if (!WorkflowStatus.canTransit(from, toStatus)) {
            throw new BusinessException("INVALID_TRANSITION",
                    "허용되지 않는 상태 전이: " + from + " -> " + toStatus);
        }
        f.setStatus(toStatus);
        Fmea saved = fmeaRepository.save(f);

        AuditAction action = switch (toStatus) {
            case WorkflowStatus.APPROVED -> AuditAction.APPROVE;
            case WorkflowStatus.DRAFT -> AuditAction.REJECT;
            default -> AuditAction.TRANSITION;
        };
        auditService.record("Fmea", id, action, comment, from, toStatus);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<FmeaItem> listItems(Long fmeaId) {
        return itemRepository.findByFmeaIdOrderByIdAsc(fmeaId);
    }

    /** RPN 내림차순 — 개선조치 우선순위 확인용. */
    @Transactional(readOnly = true)
    public List<FmeaItem> topRisks(Long fmeaId) {
        return itemRepository.findByFmeaIdOrderByRpnDesc(fmeaId);
    }

    @Transactional
    public FmeaItem addItem(FmeaItemRequest req) {
        Fmea fmea = findFmea(req.fmeaId());
        ProcessStep step = processStepRepository.findById(req.processStepId())
                .orElseThrow(() -> new NotFoundException("공정 스텝을 찾을 수 없습니다: " + req.processStepId()));
        if (!step.getProcessVersionId().equals(fmea.getProcessVersionId())) {
            throw new BusinessException("STEP_MISMATCH",
                    "해당 공정 스텝은 이 FMEA 의 공정흐름도 버전에 속하지 않습니다.");
        }
        int rpn = RpnCalculator.compute(req.severity(), req.occurrence(), req.detection());

        FmeaItem item = new FmeaItem();
        item.setFmeaId(req.fmeaId());
        item.setProcessStepId(req.processStepId());
        item.setFailureMode(req.failureMode());
        item.setFailureEffect(req.failureEffect());
        item.setSeverity(req.severity());
        item.setFailureCause(req.failureCause());
        item.setOccurrence(req.occurrence());
        item.setCurrentControl(req.currentControl());
        item.setDetection(req.detection());
        item.setRpn(rpn);
        item.setActionRecommended(req.actionRecommended());
        item.setActionOwner(req.actionOwner());
        item.setActionDueDate(req.actionDueDate());
        FmeaItem saved = itemRepository.save(item);
        auditService.record("FmeaItem", saved.getId(), AuditAction.CREATE,
                "FMEA 항목 등록", null,
                "failureMode=" + saved.getFailureMode() + " rpn=" + saved.getRpn());
        return saved;
    }

    /** 개선조치 상태 갱신(OPEN/IN_PROGRESS/DONE). */
    @Transactional
    public FmeaItem updateAction(Long itemId, String actionStatus, String comment) {
        FmeaItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("FMEA 항목을 찾을 수 없습니다: " + itemId));
        String from = item.getActionStatus();
        item.setActionStatus(actionStatus);
        FmeaItem saved = itemRepository.save(item);
        auditService.record("FmeaItem", itemId, AuditAction.UPDATE, comment, from, actionStatus);
        return saved;
    }

    private Fmea findFmea(Long id) {
        return fmeaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("FMEA 를 찾을 수 없습니다: " + id));
    }
}
