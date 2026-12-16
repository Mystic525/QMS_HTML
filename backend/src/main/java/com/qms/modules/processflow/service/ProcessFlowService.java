package com.qms.modules.processflow.service;

import com.qms.common.audit.AuditAction;
import com.qms.common.audit.AuditService;
import com.qms.common.exception.BusinessException;
import com.qms.common.exception.NotFoundException;
import com.qms.common.workflow.WorkflowStatus;
import com.qms.modules.masterdata.repository.CustomerPartRepository;
import com.qms.modules.processflow.dto.ProcessStepRequest;
import com.qms.modules.processflow.dto.ProcessVersionRequest;
import com.qms.modules.processflow.entity.ProcessStep;
import com.qms.modules.processflow.entity.ProcessVersion;
import com.qms.modules.processflow.repository.ProcessStepRepository;
import com.qms.modules.processflow.repository.ProcessVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 공정흐름도(Process Flow) 서비스. (Phase 3 Quality Loop)
 * CustomerPart 단위로 ProcessVersion 을 관리하고, 각 버전은 순번을 가진 ProcessStep 으로 구성된다.
 * ProcessStep 은 이후 PFMEA/관리계획서 항목이 FK 로 참조한다(텍스트 검색 아닌 명시적 관계).
 */
@Service
@RequiredArgsConstructor
public class ProcessFlowService {

    private final ProcessVersionRepository versionRepository;
    private final ProcessStepRepository stepRepository;
    private final CustomerPartRepository customerPartRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<ProcessVersion> listVersions(Long customerPartId) {
        return versionRepository.findByCustomerPartIdOrderByRevIndexDesc(customerPartId);
    }

    @Transactional(readOnly = true)
    public ProcessVersion getVersion(Long id) {
        return findVersion(id);
    }

    @Transactional
    public ProcessVersion createVersion(ProcessVersionRequest req) {
        if (!customerPartRepository.existsById(req.customerPartId())) {
            throw new NotFoundException("고객 품번을 찾을 수 없습니다: " + req.customerPartId());
        }
        if (versionRepository.existsByCustomerPartIdAndVersion(req.customerPartId(), req.version())) {
            throw new BusinessException("DUP_VERSION", "이미 존재하는 공정흐름도 버전입니다: " + req.version());
        }
        int nextIndex = versionRepository.findByCustomerPartIdOrderByRevIndexDesc(req.customerPartId())
                .stream().mapToInt(ProcessVersion::getRevIndex).max().orElse(0) + 1;

        ProcessVersion pv = new ProcessVersion();
        pv.setCustomerPartId(req.customerPartId());
        pv.setVersion(req.version());
        pv.setRevIndex(nextIndex);
        pv.setStatus(WorkflowStatus.DRAFT);
        pv.setChangeReason(req.changeReason());
        pv.setEffectiveFrom(req.effectiveFrom());
        ProcessVersion saved = versionRepository.save(pv);
        auditService.record("ProcessVersion", saved.getId(), AuditAction.CREATE,
                req.changeReason(), null, "version=" + saved.getVersion());
        return saved;
    }

    /** 상태 전이(승인 워크플로). 승인/반려 기록은 Audit 에 보존(덮어쓰기 금지). */
    @Transactional
    public ProcessVersion transitVersion(Long id, String toStatus, String comment) {
        ProcessVersion pv = findVersion(id);
        String from = pv.getStatus();
        if (!WorkflowStatus.canTransit(from, toStatus)) {
            throw new BusinessException("INVALID_TRANSITION",
                    "허용되지 않는 상태 전이: " + from + " -> " + toStatus);
        }
        pv.setStatus(toStatus);
        ProcessVersion saved = versionRepository.save(pv);

        AuditAction action = switch (toStatus) {
            case WorkflowStatus.APPROVED -> AuditAction.APPROVE;
            case WorkflowStatus.DRAFT -> AuditAction.REJECT;
            default -> AuditAction.TRANSITION;
        };
        auditService.record("ProcessVersion", id, action, comment, from, toStatus);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ProcessStep> listSteps(Long processVersionId) {
        return stepRepository.findByProcessVersionIdOrderByStepNoAsc(processVersionId);
    }

    @Transactional
    public ProcessStep createStep(ProcessStepRequest req) {
        findVersion(req.processVersionId());
        if (stepRepository.existsByProcessVersionIdAndStepNo(req.processVersionId(), req.stepNo())) {
            throw new BusinessException("DUP_STEP_NO",
                    "이미 존재하는 스텝 번호입니다: " + req.stepNo());
        }
        ProcessStep step = new ProcessStep();
        step.setProcessVersionId(req.processVersionId());
        step.setStepNo(req.stepNo());
        step.setStepName(req.stepName());
        step.setStepType(req.stepType());
        step.setEquipment(req.equipment());
        step.setDescription(req.description());
        ProcessStep saved = stepRepository.save(step);
        auditService.record("ProcessStep", saved.getId(), AuditAction.CREATE,
                "공정 스텝 등록", null, "stepNo=" + saved.getStepNo() + " name=" + saved.getStepName());
        return saved;
    }

    private ProcessVersion findVersion(Long id) {
        return versionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("공정흐름도 버전을 찾을 수 없습니다: " + id));
    }
}
