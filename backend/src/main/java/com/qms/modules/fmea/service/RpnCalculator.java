package com.qms.modules.fmea.service;

import com.qms.common.exception.BusinessException;

/**
 * PFMEA RPN(Risk Priority Number) 계산.
 * RPN = Severity(심각도) x Occurrence(발생도) x Detection(검출도), 각 1~10.
 * 순수 로직으로 분리하여 단위 테스트 가능하게 한다.
 */
public final class RpnCalculator {

    private RpnCalculator() {
    }

    public static int compute(Integer severity, Integer occurrence, Integer detection) {
        validateRange("severity", severity);
        validateRange("occurrence", occurrence);
        validateRange("detection", detection);
        return severity * occurrence * detection;
    }

    private static void validateRange(String field, Integer value) {
        if (value == null || value < 1 || value > 10) {
            throw new BusinessException("INVALID_FMEA_SCORE",
                    field + " 는 1~10 범위여야 합니다: " + value);
        }
    }
}
