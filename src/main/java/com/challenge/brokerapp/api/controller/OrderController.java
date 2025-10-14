package com.challenge.brokerapp.api.controller;

import com.challenge.brokerapp.application.dto.request.CreateOrderRequest;
import com.challenge.brokerapp.application.dto.response.OrderResponse;
import com.challenge.brokerapp.application.usecase.OrderUseCase;
import com.challenge.brokerapp.infrastructure.security.AuthenticatedCustomerProvider;
import com.challenge.brokerapp.util.DateTimeUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderUseCase orderUseCase;
    private final AuthenticatedCustomerProvider authenticatedCustomerProvider;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody @Valid CreateOrderRequest request) {
        UUID authenticatedCustomerId = authenticatedCustomerProvider.getCustomerId();
        return ResponseEntity.ok(orderUseCase.createOrder(request, authenticatedCustomerId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelOrder(@PathVariable UUID id) {
        UUID authenticatedCustomerId = authenticatedCustomerProvider.getCustomerId();
        orderUseCase.cancelOrder(id, authenticatedCustomerId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<?> listOrders(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        UUID authenticatedCustomerId = authenticatedCustomerProvider.getCustomerId();
        OffsetDateTime fromDateTime = DateTimeUtils.toStartOfDayOffset(from);
        OffsetDateTime toDateTime = DateTimeUtils.toEndOfDayOffset(to);
        return ResponseEntity.ok(orderUseCase.listOrders(authenticatedCustomerId, fromDateTime, toDateTime));
    }
}
