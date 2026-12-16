package com.qms.modules.processflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProcessStepRequest(
        @NotNull Long processVersionId,
        @NotNull Integer stepNo,
        @NotBlank String stepName,
        String stepType,
        String equipment,
        String description
) {
}
