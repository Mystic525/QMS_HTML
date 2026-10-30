package com.qms.integration.adapter;

import com.qms.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;

import java.util.Map;

/**
 * 어댑터 공통 베이스.
 * 외부 쓰기(push) 안전장치를 강제한다:
 *  - external-write-enabled=false 이면 push 를 거부(예외).
 */
public abstract class AbstractSystemAdapter implements SystemAdapter {

    @Value("${qms.integration.external-write-enabled:false}")
    protected boolean externalWriteEnabled;

    @Value("${qms.integration.mode:mock}")
    protected String mode;

    /** push 전에 반드시 호출. 외부 쓰기 비활성 시 예외. */
    protected void assertWriteAllowed(String entity) {
        if (!externalWriteEnabled) {
            throw new BusinessException("WRITE_DISABLED",
                    "외부 시스템 쓰기가 비활성화되어 있습니다(" + systemCode() + "/" + entity
                            + "). 승인 및 테스트 환경 검증 후 활성화하십시오.");
        }
    }

    @Override
    public Map<String, Object> push(String entity, Map<String, Object> payload) {
        assertWriteAllowed(entity);
        return doPush(entity, payload);
    }

    /** 쓰기 허용 상태에서만 호출되는 실제 push 로직. */
    protected abstract Map<String, Object> doPush(String entity, Map<String, Object> payload);
}
