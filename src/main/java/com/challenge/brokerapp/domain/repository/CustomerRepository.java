package com.challenge.brokerapp.domain.repository;

import com.challenge.brokerapp.domain.model.entity.Customer;

import java.util.Optional;

public interface CustomerRepository {
    Optional<Customer> findByUsername(String username);
}