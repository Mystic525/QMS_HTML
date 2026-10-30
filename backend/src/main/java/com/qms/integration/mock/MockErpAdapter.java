package com.qms.integration.mock;

import com.qms.integration.adapter.AbstractSystemAdapter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * ERP mock 어댑터.
 * 연동 후보: 공급업체, 구매오더, 입고/재고/출하/비용.
 */
@Component
@ConditionalOnProperty(name = "qms.integration.mode", havingValue = "mock", matchIfMissing = true)
public class MockErpAdapter extends AbstractSystemAdapter {

    @Override
    public String systemCode() {
        return "ERP";
    }

    @Override
    public List<Map<String, Object>> pull(String entity, Map<String, Object> params) {
        return switch (entity) {
            case "Supplier" -> List.of(
                    Map.of("supplierCode", "SUP-001", "name", "Acme Parts", "grade", "A"));
            case "PurchaseOrder" -> List.of(
                    Map.of("poNo", "PO-20260101-001", "supplier", "SUP-001", "amount", 15000));
            default -> List.of(Map.of("_note", "mock ERP pull", "entity", entity));
        };
    }

    @Override
    protected Map<String, Object> doPush(String entity, Map<String, Object> payload) {
        return Map.of("system", "ERP", "entity", entity, "accepted", true, "payload", payload);
    }
}
