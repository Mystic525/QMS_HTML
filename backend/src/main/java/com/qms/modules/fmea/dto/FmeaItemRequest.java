package com.qms.modules.fmea.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record FmeaItemRequest(
        @NotNull Long fmeaId,
        @NotNull Long processStepId,
        @NotBlank String failureMode,
        String failureEffect,
        @NotNull @Min(1) @Max(10) Integer severity,
        String failureCause,
        @NotNull @Min(1) @Max(10) Integer occurrence,
        String currentControl,
        @NotNull @Min(1) @Max(10) Integer detection,
        String actionRecommended,
        String actionOwner,
        LocalDate actionDueDate
) {
}
