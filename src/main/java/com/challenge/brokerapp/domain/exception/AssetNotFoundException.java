package com.challenge.brokerapp.domain.exception;


public class AssetNotFoundException extends RuntimeException {
    public AssetNotFoundException(String message) {
        super(message);
    }
}