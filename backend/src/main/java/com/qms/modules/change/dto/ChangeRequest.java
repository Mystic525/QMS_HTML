package com.qms.modules.change.dto;

import jakarta.validation.constraints.NotBlank;

public record ChangeRequest(
        @NotBlank String changeNo,
        @NotBlank String changeType,  // EO/ECN/4M/EWO/PCR
        @NotBlank String title,
        String description,
        Long productId
) {
}
