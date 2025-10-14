package com.challenge.brokerapp.application.interfaces;

import com.challenge.brokerapp.domain.model.entity.Customer;

import java.util.UUID;

public interface CustomerProvider {
    Customer getAuthenticatedCustomer();

    boolean isAdmin();

    UUID getCustomerId();
}
