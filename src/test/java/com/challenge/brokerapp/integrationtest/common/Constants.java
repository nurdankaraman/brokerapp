package com.challenge.brokerapp.integrationtest.common;

import java.time.LocalDate;
import java.util.UUID;

public final class Constants {
    private Constants() {
        throw new IllegalStateException("It is a constants class!!");
    }

    public static final String LOCAL_HOST = "http://localhost:";
    public static final String ORDER_ENDPOINT = "/api/orders";
    public static final UUID CUSTOMER_ID = UUID.fromString("fee9580f-d3d6-422d-a95c-d845898babe4");
    public static final String ASSET_NAME_ING = "ING";

    public static final String ASSET_NAME_TRY = "TRY";
    public static final LocalDate FROM = LocalDate.of(2020, 1, 1);
    public static final LocalDate TO = LocalDate.now();

    public static final String MATCH_ENDPOINT = "/api/admin/orders/match";


}
