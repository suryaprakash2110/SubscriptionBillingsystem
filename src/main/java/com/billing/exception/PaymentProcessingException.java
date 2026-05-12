package com.billing.exception;

@SuppressWarnings("serial")
public class PaymentProcessingException extends RuntimeException {
    
    private final String transactionId;
    
    public PaymentProcessingException(String message) {
        super(message);
        this.transactionId = null;
    }
    
    public PaymentProcessingException(String message, String transactionId) {
        super(message);
        this.transactionId = transactionId;
    }
    
    public PaymentProcessingException(String message, Throwable cause) {
        super(message, cause);
        this.transactionId = null;
    }
    
    // Getter
    public String getTransactionId() {
        return transactionId;
    }
}