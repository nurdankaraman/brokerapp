package com.challenge.brokerapp.infrastructure.persistence;


import com.challenge.brokerapp.domain.model.entity.Customer;
import com.challenge.brokerapp.domain.repository.CustomerRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaCustomerRepository extends JpaRepository<Customer, UUID>, CustomerRepository {
    @Override
    Optional<Customer> findByUsername(String username);
}