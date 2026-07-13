package com.vrls.exception;

public class AlreadyExistsException extends DuplicateResourceException {

    public AlreadyExistsException(String message) {
        super(message);
    }

    public AlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}