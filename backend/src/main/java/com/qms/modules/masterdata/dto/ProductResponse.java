package com.qms.modules.masterdata.dto;

import com.qms.modules.masterdata.entity.Product;

import java.time.Instant;

public record ProductResponse(
        Long id,
        String internalCode,
        String name,
        String category,
        String status,
        String description,
        Instant createdAt,
        String createdBy
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getInternalCode(), p.getName(),
                p.getCategory(), p.getStatus(), p.getDescription(),
                p.getCreatedAt(), p.getCreatedBy());
    }
}
