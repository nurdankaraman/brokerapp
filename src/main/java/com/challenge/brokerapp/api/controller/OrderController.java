package com.challenge.brokerapp.api.controller;

import com.challenge.brokerapp.application.dto.request.CreateOrderRequest;
import com.challenge.brokerapp.application.dto.response.OrderResponse;
import com.challenge.brokerapp.application.interfaces.CustomerProvider;
import com.challenge.brokerapp.application.usecase.OrderUseCase;
import com.challenge.brokerapp.util.DateTimeUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderUseCase orderUseCase;
    private final CustomerProvider customerProvider;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody @Valid CreateOrderRequest request) {
        UUID authenticatedCustomerId = customerProvider.getCustomerId();
        return ResponseEntity.ok(orderUseCase.createOrder(request, authenticatedCustomerId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelOrder(@PathVariable UUID id) {
        UUID authenticatedCustomerId = customerProvider.getCustomerId();
        orderUseCase.cancelOrder(id, authenticatedCustomerId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> listOrders(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        UUID authenticatedCustomerId = customerProvider.getCustomerId();
        OffsetDateTime fromDateTime = DateTimeUtils.toStartOfDayOffset(from);
        OffsetDateTime toDateTime = DateTimeUtils.toEndOfDayOffset(to);
        return ResponseEntity.ok(orderUseCase.listOrders(authenticatedCustomerId, fromDateTime, toDateTime));
    }
}
