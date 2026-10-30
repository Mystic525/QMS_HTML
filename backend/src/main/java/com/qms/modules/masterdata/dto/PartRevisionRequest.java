package com.qms.modules.masterdata.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PartRevisionRequest(
        @NotNull Long customerPartId,
        @NotBlank String revision,
        String changeReason,
        LocalDate effectiveFrom
) {
}
