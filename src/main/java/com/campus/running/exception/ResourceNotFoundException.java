package com.campus.running.exception;

/**
 * 资源不存在异常
 */
public class ResourceNotFoundException extends RuntimeException {
    
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    public ResourceNotFoundException(String resourceName, Object id) {
        super(String.format("%s不存在，ID: %s", resourceName, id));
    }
}
