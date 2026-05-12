package com.billing.exception;

@SuppressWarnings("serial")
public class ForbiddenException extends RuntimeException {
    
    public ForbiddenException(String message) {
        super(message);
    }
    
    public ForbiddenException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public ForbiddenException() {
        super("Access forbidden. You don't have permission to perform this action.");
    }
}