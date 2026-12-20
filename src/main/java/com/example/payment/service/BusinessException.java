package com.example.payment.service;

/**
 * Thrown when an action is not allowed by the business rules.
 * The message is shown to the user.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
