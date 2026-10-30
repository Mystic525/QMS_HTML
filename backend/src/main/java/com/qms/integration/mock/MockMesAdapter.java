package com.qms.integration.mock;

import com.qms.integration.adapter.AbstractSystemAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * MES mock 어댑터.
 * 연동 후보: 작업지시, LOT/Serial, 공정, 설비, 생산실적, 불량/재작업/폐기, 검사결과, 공정조건.
 */
@Component
@ConditionalOnProperty(name = "qms.integration.mode", havingValue = "mock", matchIfMissing = true)
public class MockMesAdapter extends AbstractSystemAdapter {

    @Override
    public String systemCode() {
        return "MES";
    }

    @Override
    public List<Map<String, Object>> pull(String entity, Map<String, Object> params) {
        return switch (entity) {
            case "WorkOrder" -> List.of(
                    Map.of("woNo", "WO-20260101-001", "part", "SAP-MAT-0001", "qty", 100));
            case "LotSerial" -> List.of(
                    Map.of("lot", "LOT-0001", "serialFrom", "SN0001", "serialTo", "SN0100"));
            default -> List.of(Map.of("_note", "mock MES pull", "entity", entity));
        };
    }

    @Override
    protected Map<String, Object> doPush(String entity, Map<String, Object> payload) {
        return Map.of("system", "MES", "entity", entity, "accepted", true, "payload", payload);
    }
}
