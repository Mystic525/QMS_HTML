package com.qms.common.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qms.common.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Audit Trail 기록 서비스.
 * 모든 핵심 변경(생성/수정/삭제/승인)은 이 서비스를 통해 기록한다.
 * 원칙: 사용자·시각·변경 전후 값·사유 보존, 승인 기록은 덮어쓰지 않음.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditLogRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void record(String entityType, Object entityId, AuditAction action,
                       String reason, Object before, Object after) {
        AuditLog logEntry = new AuditLog();
        logEntry.setEntityType(entityType);
        logEntry.setEntityId(entityId == null ? null : String.valueOf(entityId));
        logEntry.setAction(action.name());
        logEntry.setActor(SecurityUtil.currentUsername());
        logEntry.setReason(reason);
        logEntry.setBeforeValue(toJson(before));
        logEntry.setAfterValue(toJson(after));
        logEntry.setTraceId(MDC.get("traceId"));
        repository.save(logEntry);
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            log.warn("audit JSON 직렬화 실패: {}", e.getMessage());
            return String.valueOf(value);
        }
    }
}
