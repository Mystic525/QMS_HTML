package com.qms.modules.masterdata.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CustomerPartRequest(
        @NotNull Long productId,
        @NotNull Long customerId,
        @NotBlank String customerPartNo,
        String customerPartName
) {
}
