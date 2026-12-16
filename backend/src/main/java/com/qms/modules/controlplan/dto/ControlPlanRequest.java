package com.qms.modules.controlplan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ControlPlanRequest(
        @NotNull Long processVersionId,
        @NotBlank String version,
        String changeReason
) {
}
