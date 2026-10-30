package com.qms.modules.masterdata.dto;

import jakarta.validation.constraints.NotNull;

public record PartRelationRequest(
        @NotNull Long predecessorPartId,
        @NotNull Long successorPartId,
        String relationType,
        String changeBasis,
        boolean inheritDocument,
        boolean inheritProcess,
        boolean inheritFmea,
        boolean inheritControlPlan,
        boolean inheritInspection,
        String applicabilityNote
) {
}
