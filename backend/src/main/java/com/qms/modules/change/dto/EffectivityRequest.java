package com.qms.modules.change.dto;

import java.time.LocalDate;

public record EffectivityRequest(
        LocalDate effectiveDate,
        String plant,
        String line,
        String lotNo,
        String serialFrom,
        String serialTo,
        String note
) {
}
