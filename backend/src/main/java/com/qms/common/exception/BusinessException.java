package com.qms.common.exception;

/**
 * 비즈니스 규칙 위반(상태 전이 불가, 중복, 미발견 등)에 사용.
 */
public class BusinessException extends RuntimeException {
    private final String code;

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
