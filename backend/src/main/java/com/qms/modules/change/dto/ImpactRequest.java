package com.qms.modules.change.dto;

public record ImpactRequest(
        String changePattern,  // A/B/C/D
        boolean impactDocument,
        boolean impactProcess,
        boolean impactFmea,
        boolean impactControlPlan,
        boolean impactInspection
) {
}
