package com.challenge.brokerapp.domain.exception;

public class AuthenticatedCustomerNotFoundException extends RuntimeException {
    public AuthenticatedCustomerNotFoundException(String message) {
        super(message);
    }
}
