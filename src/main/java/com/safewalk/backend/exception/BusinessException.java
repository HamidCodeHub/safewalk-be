package com.safewalk.backend.exception;

public class BusinessException  extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
