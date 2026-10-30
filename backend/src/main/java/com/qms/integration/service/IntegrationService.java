package com.qms.integration.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qms.common.audit.AuditAction;
import com.qms.common.audit.AuditService;
import com.qms.common.exception.BusinessException;
import com.qms.common.exception.NotFoundException;
import com.qms.common.security.SecurityUtil;
import com.qms.integration.adapter.SystemAdapter;
import com.qms.integration.entity.IntegrationErrorQueue;
import com.qms.integration.entity.IntegrationJob;
import com.qms.integration.repository.IntegrationErrorQueueRepository;
import com.qms.integration.repository.IntegrationJobRepository;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Integration Center 서비스.
 * 안전장치: 멱등(중복 수신 방지), 재시도/오류큐, 추적ID, Secret 미로그, 외부쓰기 가드(어댑터).
 */
@Service
@Slf4j
public class IntegrationService {

    private final Map<String, SystemAdapter> adapters;
    private final IntegrationJobRepository jobRepository;
    private final IntegrationErrorQueueRepository errorQueueRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public IntegrationService(List<SystemAdapter> adapterList,
                              IntegrationJobRepository jobRepository,
                              IntegrationErrorQueueRepository errorQueueRepository,
                              AuditService auditService,
                              ObjectMapper objectMapper) {
        this.adapters = adapterList.stream()
                .collect(java.util.stream.Collectors.toMap(SystemAdapter::systemCode, a -> a));
        this.jobRepository = jobRepository;
        this.errorQueueRepository = errorQueueRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    private SystemAdapter adapter(String system) {
        SystemAdapter a = adapters.get(system);
        if (a == null) {
            throw new NotFoundException("등록되지 않은 연동 시스템: " + system);
        }
        return a;
    }

    /**
     * 외부 -> QMS 조회(pull). 멱등키로 중복 수신을 방지한다.
     */
    @Transactional
    public IntegrationJob pull(String system, String entity, String idempotencyKey,
                               Map<String, Object> params) {
        // 멱등성 체크
        if (idempotencyKey != null) {
            Optional<IntegrationJob> existing = jobRepository
                    .findBySourceSystemAndEntityAndIdempotencyKey(system, entity, idempotencyKey);
            if (existing.isPresent()) {
                log.info("중복 수신 감지(skip): {}/{}/{}", system, entity, idempotencyKey);
                return existing.get();
            }
        }

        IntegrationJob job = newJob(system, "QMS", "IN", entity, idempotencyKey);
        job = jobRepository.save(job);
        try {
            List<Map<String, Object>> data = adapter(system).pull(entity, params);
            job.setPayload(safeJson(data));
            job.setStatus("SUCCESS");
            job.setUpdatedAt(Instant.now());
            auditService.record("IntegrationJob", job.getId(), AuditAction.INTEGRATION,
                    "pull " + system + "/" + entity, null, "count=" + data.size());
        } catch (Exception ex) {
            handleFailure(job, ex);
        }
        return jobRepository.save(job);
    }

    /**
     * QMS -> 외부 전송(push). 어댑터가 외부쓰기 가드를 적용한다.
     */
    @Transactional
    public IntegrationJob push(String system, String entity, String idempotencyKey,
                               Map<String, Object> payload) {
        if (idempotencyKey != null) {
            Optional<IntegrationJob> existing = jobRepository
                    .findBySourceSystemAndEntityAndIdempotencyKey("QMS", entity, idempotencyKey);
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        IntegrationJob job = newJob("QMS", system, "OUT", entity, idempotencyKey);
        job = jobRepository.save(job);
        try {
            Map<String, Object> result = adapter(system).push(entity, payload);
            job.setPayload(safeJson(result));
            job.setStatus("SUCCESS");
            job.setUpdatedAt(Instant.now());
            auditService.record("IntegrationJob", job.getId(), AuditAction.INTEGRATION,
                    "push " + system + "/" + entity, null, "accepted");
        } catch (Exception ex) {
            handleFailure(job, ex);
        }
        return jobRepository.save(job);
    }

    /** 오류큐 항목 수동 재처리. */
    @Transactional
    public IntegrationJob retry(Long jobId) {
        IntegrationJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundException("연동 작업을 찾을 수 없습니다: " + jobId));
        if (job.getRetryCount() >= job.getMaxRetry()) {
            throw new BusinessException("RETRY_EXCEEDED", "최대 재시도 횟수를 초과했습니다.");
        }
        job.setRetryCount(job.getRetryCount() + 1);
        job.setStatus("RETRY");
        job.setUpdatedAt(Instant.now());
        // 실제 재처리 로직은 원 작업 종류에 따라 분기(여기선 상태만 갱신; mock)
        auditService.record("IntegrationJob", jobId, AuditAction.INTEGRATION,
                "수동 재처리", null, "retry=" + job.getRetryCount());
        return jobRepository.save(job);
    }

    @Transactional(readOnly = true)
    public List<IntegrationErrorQueue> errorQueue() {
        return errorQueueRepository.findByResolvedFalse();
    }

    @Transactional(readOnly = true)
    public List<String> registeredSystems() {
        return adapters.keySet().stream().sorted().toList();
    }

    // ---------------- helpers ----------------

    private IntegrationJob newJob(String source, String target, String direction,
                                  String entity, String idempotencyKey) {
        IntegrationJob job = new IntegrationJob();
        job.setSourceSystem(source);
        job.setTargetSystem(target);
        job.setDirection(direction);
        job.setEntity(entity);
        job.setIdempotencyKey(idempotencyKey);
        job.setTriggerType("MANUAL");
        job.setStatus("RUNNING");
        job.setTraceId(MDC.get("traceId"));
        job.setOwner(SecurityUtil.currentUsername());
        return job;
    }

    private void handleFailure(IntegrationJob job, Exception ex) {
        log.warn("연동 실패 job={} msg={}", job.getId(), ex.getMessage());
        job.setStatus("FAILED");
        job.setUpdatedAt(Instant.now());
        IntegrationErrorQueue eq = new IntegrationErrorQueue();
        eq.setJobId(job.getId());
        eq.setErrorCode(ex instanceof BusinessException be ? be.getCode() : "ERROR");
        eq.setErrorMsg(ex.getMessage());
        eq.setPayload(job.getPayload());
        errorQueueRepository.save(eq);
    }

    private String safeJson(Object o) {
        try {
            return objectMapper.writeValueAsString(o);
        } catch (Exception e) {
            return String.valueOf(o);
        }
    }
}
