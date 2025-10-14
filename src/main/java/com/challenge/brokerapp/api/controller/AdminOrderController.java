package com.challenge.brokerapp.api.controller;

import com.challenge.brokerapp.application.usecase.AdminOrderMatchUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderMatchUseCase adminOrderMatchUseCase;

    @PostMapping("/match")
    public ResponseEntity<Void> matchPendingOrders() {
        adminOrderMatchUseCase.matchPendingOrders();
        return ResponseEntity.ok().build();
    }
}
