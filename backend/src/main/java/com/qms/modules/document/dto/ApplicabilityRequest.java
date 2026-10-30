package com.qms.modules.document.dto;

import jakarta.validation.constraints.NotNull;

public record ApplicabilityRequest(
        @NotNull Long documentRevisionId,
        Long customerPartId,
        Long partRevisionId,
        String note
) {
}
