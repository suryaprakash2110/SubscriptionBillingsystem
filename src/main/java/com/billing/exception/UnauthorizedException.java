package com.billing.exception;

@SuppressWarnings("serial")
public class UnauthorizedException extends RuntimeException {
    
    public UnauthorizedException(String message) {
        super(message);
    }
    
    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public UnauthorizedException() {
        super("Authentication required. Please login to access this resource.");
    }
}