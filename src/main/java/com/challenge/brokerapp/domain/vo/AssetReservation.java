package com.challenge.brokerapp.domain.vo;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record AssetReservation(
        UUID customerId,
        String assetName,
        BigDecimal amount
) {
    public AssetReservation {
        if (customerId == null) {
            throw new IllegalArgumentException("CustomerId is required");
        }
        if (assetName == null || assetName.isBlank()) {
            throw new IllegalArgumentException("Asset name is required");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}

