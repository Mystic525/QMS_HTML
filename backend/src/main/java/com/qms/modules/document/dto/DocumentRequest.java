package com.qms.modules.document.dto;

import jakarta.validation.constraints.NotBlank;

public record DocumentRequest(
        @NotBlank String docCode,
        @NotBlank String title,
        @NotBlank String docType,
        String owner
) {
}
