package com.challenge.brokerapp.domain.vo;

import com.challenge.brokerapp.domain.model.enums.OrderSide;
import lombok.With;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.UUID;

@With
public record CreateOrderCommand(
        UUID customerId,
        String assetName,
        OrderSide side,
        BigDecimal size,
        BigDecimal price
) {
    public CreateOrderCommand {
        if (size == null || size.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Size must be positive");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }
        if (!EnumSet.of(OrderSide.BUY, OrderSide.SELL).contains(side)) {
            throw new IllegalArgumentException("Order side must be BUY or SELL: " + side);
        }

    }
}
