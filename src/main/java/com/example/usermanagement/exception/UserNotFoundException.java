package com.example.usermanagement.exception;

/**
 * 用户未找到异常
 */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
    
    public UserNotFoundException(Long id) {
        super("用户未找到，ID: " + id);
    }
}