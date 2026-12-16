package com.qms.modules.processflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ProcessVersionRequest(
        @NotNull Long customerPartId,
        @NotBlank String version,
        String changeReason,
        LocalDate effectiveFrom
) {
}
