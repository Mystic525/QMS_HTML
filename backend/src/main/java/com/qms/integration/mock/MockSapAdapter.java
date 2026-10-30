package com.qms.integration.mock;

import com.qms.integration.adapter.AbstractSystemAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * SAP mock 어댑터. 실제 BAPI/RFC/OData 연결 전 개발/테스트용 가짜 데이터 제공.
 * 연동 후보: Material/품번, BOM, Routing, Vendor, 변경번호, Inspection Lot/검사결과.
 */
@Component
@ConditionalOnProperty(name = "qms.integration.mode", havingValue = "mock", matchIfMissing = true)
public class MockSapAdapter extends AbstractSystemAdapter {

    @Override
    public String systemCode() {
        return "SAP";
    }

    @Override
    public List<Map<String, Object>> pull(String entity, Map<String, Object> params) {
        return switch (entity) {
            case "Material" -> List.of(
                    Map.of("materialNo", "SAP-MAT-0001", "desc", "Bracket Assy", "unit", "EA"),
                    Map.of("materialNo", "SAP-MAT-0002", "desc", "Cover Plate", "unit", "EA"));
            case "BOM" -> List.of(
                    Map.of("parent", "SAP-MAT-0001", "child", "SAP-MAT-0002", "qty", 2));
            default -> List.of(Map.of("_note", "mock SAP pull", "entity", entity));
        };
    }

    @Override
    protected Map<String, Object> doPush(String entity, Map<String, Object> payload) {
        // 실제 운영에서는 승인된 인터페이스로만 전송. 여기선 mock echo.
        return Map.of("system", "SAP", "entity", entity, "accepted", true, "payload", payload);
    }
}
