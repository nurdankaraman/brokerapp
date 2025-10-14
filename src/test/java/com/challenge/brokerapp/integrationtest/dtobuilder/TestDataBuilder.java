package com.challenge.brokerapp.integrationtest.dtobuilder;

import com.challenge.brokerapp.application.dto.request.CreateOrderRequest;
import com.challenge.brokerapp.domain.model.entity.Asset;
import com.challenge.brokerapp.domain.model.enums.OrderSide;

import java.math.BigDecimal;
import java.util.UUID;

import static com.challenge.brokerapp.integrationtest.common.Constants.*;

public class TestDataBuilder {
    public static CreateOrderRequest getCreateOrderRequest(UUID customerId, String size, String price,OrderSide side) {
        return CreateOrderRequest.builder()
                .customerId(customerId)
                .size(new BigDecimal(size))
                .side(side)
                .assetName(ASSET_NAME_ING)
                .price(new BigDecimal(price)).build();
    }


    public static Asset getAsset(UUID customerId,String assetName,Integer size, Integer usableSize) {
        return Asset.builder()
                .customerId(customerId)
                .assetName(assetName )
                .size(BigDecimal.valueOf(size))
                .usableSize(BigDecimal.valueOf(usableSize)).build();
    }
}
