package com.qms.modules.masterdata.dto;

import jakarta.validation.constraints.NotBlank;

public record ProductRequest(
        @NotBlank String internalCode,
        @NotBlank String name,
        String category,
        String description
) {
}
