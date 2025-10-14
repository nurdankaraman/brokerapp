package com.challenge.brokerapp.application.dto.response;

import com.challenge.brokerapp.domain.model.enums.OrderSide;
import com.challenge.brokerapp.domain.model.enums.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private UUID id;
    private UUID customerId;
    private String assetName;
    private OrderSide orderSide;
    private BigDecimal size;
    private BigDecimal price;
    private OrderStatus status;
}
