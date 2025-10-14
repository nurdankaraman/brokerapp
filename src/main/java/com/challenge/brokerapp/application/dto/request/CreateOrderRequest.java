package com.challenge.brokerapp.application.dto.request;

import com.challenge.brokerapp.domain.model.enums.OrderSide;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequest {
    @NotNull
    private UUID customerId;

    @NotBlank
    private String assetName;

    @NotNull
    private OrderSide side;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal size;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal price;
}
