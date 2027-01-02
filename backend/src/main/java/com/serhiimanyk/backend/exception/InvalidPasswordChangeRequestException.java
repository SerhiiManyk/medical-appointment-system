package com.serhiimanyk.backend.exception;

public class InvalidPasswordChangeRequestException extends RuntimeException {
    public InvalidPasswordChangeRequestException(String message) {
        super(message);
    }
}
