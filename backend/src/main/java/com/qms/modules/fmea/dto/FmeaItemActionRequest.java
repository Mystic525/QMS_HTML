package com.qms.modules.fmea.dto;

import jakarta.validation.constraints.NotBlank;

public record FmeaItemActionRequest(
        @NotBlank String actionStatus,
        String comment
) {
}
