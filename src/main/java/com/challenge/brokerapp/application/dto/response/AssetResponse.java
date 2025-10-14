package com.challenge.brokerapp.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssetResponse {
    private String customerId;
    private String assetName;
    private BigDecimal size;
    private BigDecimal usableSize;
}

