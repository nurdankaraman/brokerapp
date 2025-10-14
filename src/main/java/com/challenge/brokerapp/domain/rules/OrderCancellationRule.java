package com.challenge.brokerapp.domain.rules;

import com.challenge.brokerapp.domain.model.entity.Order;
import com.challenge.brokerapp.domain.model.enums.OrderStatus;

public final class OrderCancellationRule {
    OrderCancellationRule() {
        throw new IllegalStateException("It is a constants class!!");
    }

    public static void validateCancelable(Order order) {
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be canceled. OrderStatus: " + order.getStatus());
        }
    }
}
