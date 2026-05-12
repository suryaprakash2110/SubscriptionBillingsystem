package com.billing.exception;

@SuppressWarnings("serial")
public class InvalidRequestException extends RuntimeException {
    
    private final String errorCode;
    
    public InvalidRequestException(String message) {
        super(message);
        this.errorCode = "INVALID_001";
    }
    
    public InvalidRequestException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public InvalidRequestException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "INVALID_001";
    }
    
    // Getter
    public String getErrorCode() {
        return errorCode;
    }
}