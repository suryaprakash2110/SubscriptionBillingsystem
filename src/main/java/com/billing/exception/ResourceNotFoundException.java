package com.billing.exception;

import lombok.Getter;

@SuppressWarnings("serial")
@Getter
public class ResourceNotFoundException extends RuntimeException {
    
    private final String resourceName;
    private final String fieldName;
    private final Object fieldValue;
    
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s : '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }
    
    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = null;
        this.fieldName = null;
        this.fieldValue = null;
    }
    
    public ResourceNotFoundException(String resourceName, Long id) {
        super(String.format("%s not found with id : '%d'", resourceName, id));
        this.resourceName = resourceName;
        this.fieldName = "id";
        this.fieldValue = id;
    }
    
    public ResourceNotFoundException(String resourceName, String email) {
        super(String.format("%s not found with email : '%s'", resourceName, email));
        this.resourceName = resourceName;
        this.fieldName = "email";
        this.fieldValue = email;
    }
}