package com.qms.modules.fmea.service;

import com.qms.common.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * RPN(Risk Priority Number) 계산 단위 테스트.
 * RPN = severity * occurrence * detection, 각 1~10.
 */
class RpnCalculatorTest {

    @Test
    void computesProductOfThreeScores() {
        assertThat(RpnCalculator.compute(5, 4, 3)).isEqualTo(60);
    }

    @Test
    void minimumBoundaryIsAllowed() {
        assertThat(RpnCalculator.compute(1, 1, 1)).isEqualTo(1);
    }

    @Test
    void maximumBoundaryIsAllowed() {
        assertThat(RpnCalculator.compute(10, 10, 10)).isEqualTo(1000);
    }

    @Test
    void rejectsScoreBelowOne() {
        assertThatThrownBy(() -> RpnCalculator.compute(0, 5, 5))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("severity");
    }

    @Test
    void rejectsScoreAboveTen() {
        assertThatThrownBy(() -> RpnCalculator.compute(5, 11, 5))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("occurrence");
    }

    @Test
    void rejectsNullScore() {
        assertThatThrownBy(() -> RpnCalculator.compute(5, 5, null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("detection");
    }
}
