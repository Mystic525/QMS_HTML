package com.qms.modules.controlplan.service;

import com.qms.common.audit.AuditAction;
import com.qms.common.audit.AuditService;
import com.qms.common.exception.BusinessException;
import com.qms.common.exception.NotFoundException;
import com.qms.common.workflow.WorkflowStatus;
import com.qms.modules.controlplan.dto.ControlPlanItemRequest;
import com.qms.modules.controlplan.dto.ControlPlanRequest;
import com.qms.modules.controlplan.entity.ControlPlan;
import com.qms.modules.controlplan.entity.ControlPlanItem;
import com.qms.modules.controlplan.repository.ControlPlanItemRepository;
import com.qms.modules.controlplan.repository.ControlPlanRepository;
import com.qms.modules.processflow.entity.ProcessStep;
import com.qms.modules.processflow.repository.ProcessStepRepository;
import com.qms.modules.processflow.repository.ProcessVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 관리계획서(Control Plan) 서비스. (Phase 3 Quality Loop)
 * ProcessVersion 단위로 ControlPlan 버전을 관리하고, 각 항목은 ProcessStep 을 FK 로 참조한다.
 */
@Service
@RequiredArgsConstructor
public class ControlPlanService {

    private final ControlPlanRepository planRepository;
    private final ControlPlanItemRepository itemRepository;
    private final ProcessVersionRepository processVersionRepository;
    private final ProcessStepRepository processStepRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<ControlPlan> listByProcessVersion(Long processVersionId) {
        return planRepository.findByProcessVersionIdOrderByRevIndexDesc(processVersionId);
    }

    @Transactional
    public ControlPlan create(ControlPlanRequest req) {
        if (!processVersionRepository.existsById(req.processVersionId())) {
            throw new NotFoundException("공정흐름도 버전을 찾을 수 없습니다: " + req.processVersionId());
        }
        if (planRepository.existsByProcessVersionIdAndVersion(req.processVersionId(), req.version())) {
            throw new BusinessException("DUP_VERSION", "이미 존재하는 관리계획서 버전입니다: " + req.version());
        }
        int nextIndex = planRepository.findByProcessVersionIdOrderByRevIndexDesc(req.processVersionId())
                .stream().mapToInt(ControlPlan::getRevIndex).max().orElse(0) + 1;

        ControlPlan cp = new ControlPlan();
        cp.setProcessVersionId(req.processVersionId());
        cp.setVersion(req.version());
        cp.setRevIndex(nextIndex);
        cp.setStatus(WorkflowStatus.DRAFT);
        cp.setChangeReason(req.changeReason());
        ControlPlan saved = planRepository.save(cp);
        auditService.record("ControlPlan", saved.getId(), AuditAction.CREATE,
                req.changeReason(), null, "version=" + saved.getVersion());
        return saved;
    }

    @Transactional
    public ControlPlan transit(Long id, String toStatus, String comment) {
        ControlPlan cp = findPlan(id);
        String from = cp.getStatus();
        if (!WorkflowStatus.canTransit(from, toStatus)) {
            throw new BusinessException("INVALID_TRANSITION",
                    "허용되지 않는 상태 전이: " + from + " -> " + toStatus);
        }
        cp.setStatus(toStatus);
        ControlPlan saved = planRepository.save(cp);

        AuditAction action = switch (toStatus) {
            case WorkflowStatus.APPROVED -> AuditAction.APPROVE;
            case WorkflowStatus.DRAFT -> AuditAction.REJECT;
            default -> AuditAction.TRANSITION;
        };
        auditService.record("ControlPlan", id, action, comment, from, toStatus);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ControlPlanItem> listItems(Long controlPlanId) {
        return itemRepository.findByControlPlanIdOrderByIdAsc(controlPlanId);
    }

    @Transactional
    public ControlPlanItem addItem(ControlPlanItemRequest req) {
        ControlPlan plan = findPlan(req.controlPlanId());
        ProcessStep step = processStepRepository.findById(req.processStepId())
                .orElseThrow(() -> new NotFoundException("공정 스텝을 찾을 수 없습니다: " + req.processStepId()));
        if (!step.getProcessVersionId().equals(plan.getProcessVersionId())) {
            throw new BusinessException("STEP_MISMATCH",
                    "해당 공정 스텝은 이 관리계획서의 공정흐름도 버전에 속하지 않습니다.");
        }
        ControlPlanItem item = new ControlPlanItem();
        item.setControlPlanId(req.controlPlanId());
        item.setProcessStepId(req.processStepId());
        item.setCharacteristic(req.characteristic());
        item.setSpecification(req.specification());
        item.setControlMethod(req.controlMethod());
        item.setSampleSize(req.sampleSize());
        item.setFrequency(req.frequency());
        item.setReactionPlan(req.reactionPlan());
        ControlPlanItem saved = itemRepository.save(item);
        auditService.record("ControlPlanItem", saved.getId(), AuditAction.CREATE,
                "관리계획서 항목 등록", null, "characteristic=" + saved.getCharacteristic());
        return saved;
    }

    private ControlPlan findPlan(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("관리계획서를 찾을 수 없습니다: " + id));
    }
}
