package com.qms.modules.document.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record RevisionRequest(
        @NotNull Long documentId,
        @NotBlank String revision,
        String summary,
        String filePath,
        String changeReason,
        LocalDate effectiveFrom
) {
}
