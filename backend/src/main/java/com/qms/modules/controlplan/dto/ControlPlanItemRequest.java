package com.qms.modules.controlplan.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ControlPlanItemRequest(
        @NotNull Long controlPlanId,
        @NotNull Long processStepId,
        @NotBlank String characteristic,
        String specification,
        String controlMethod,
        String sampleSize,
        String frequency,
        String reactionPlan
) {
}
