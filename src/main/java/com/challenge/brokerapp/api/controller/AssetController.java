package com.challenge.brokerapp.api.controller;

import com.challenge.brokerapp.application.dto.response.AssetResponse;
import com.challenge.brokerapp.application.usecase.AssetUseCase;
import com.challenge.brokerapp.domain.model.entity.Customer;
import com.challenge.brokerapp.infrastructure.security.AuthenticatedCustomerProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetUseCase assetUseCase;
    private final AuthenticatedCustomerProvider authenticatedCustomerProvider;


    @GetMapping
    public ResponseEntity<List<AssetResponse>> getAssets(@RequestParam UUID customerId) {
        Customer current = authenticatedCustomerProvider.getAuthenticatedCustomer();

        if (!authenticatedCustomerProvider.isAdmin()) {
            customerId = current.getId();
        }
        return ResponseEntity.ok(assetUseCase.getAssetsByCustomer(customerId));
    }
}

