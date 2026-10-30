package com.qms.modules.change.dto;

public record PpapDecisionRequest(
        Boolean requiresPpap,
        Boolean requiresIsir,
        Boolean requiresPpa
) {
}
