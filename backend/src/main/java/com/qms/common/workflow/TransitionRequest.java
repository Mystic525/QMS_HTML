package com.qms.common.workflow;

import jakarta.validation.constraints.NotBlank;

/**
 * 상태 전이 공통 요청 DTO. process-flow/fmea/control-plan 컨트롤러가 공유한다.
 */
public record TransitionRequest(@NotBlank String toStatus, String comment) {
}
