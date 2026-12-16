package com.qms.modules.fmea.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FmeaRequest(
        @NotNull Long processVersionId,
        @NotBlank String version,
        String changeReason
) {
}
