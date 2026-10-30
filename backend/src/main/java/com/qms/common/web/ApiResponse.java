package com.qms.common.web;

import java.time.Instant;

/**
 * 표준 API 응답 래퍼.
 */
public record ApiResponse<T>(
        boolean success,
        T data,
        String error,
        String traceId,
        Instant timestamp
) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null, null, Instant.now());
    }

    public static <T> ApiResponse<T> fail(String error, String traceId) {
        return new ApiResponse<>(false, null, error, traceId, Instant.now());
    }
}
