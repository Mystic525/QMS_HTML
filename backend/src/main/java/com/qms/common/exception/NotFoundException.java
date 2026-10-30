package com.qms.common.exception;

/**
 * 리소스 미발견.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
