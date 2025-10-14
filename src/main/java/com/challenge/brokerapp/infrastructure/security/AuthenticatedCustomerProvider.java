package com.challenge.brokerapp.infrastructure.security;

import com.challenge.brokerapp.application.interfaces.CustomerProvider;
import com.challenge.brokerapp.domain.exception.AuthenticatedCustomerNotFoundException;
import com.challenge.brokerapp.domain.model.entity.Customer;
import com.challenge.brokerapp.domain.model.enums.Role;
import com.challenge.brokerapp.infrastructure.persistence.JpaCustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AuthenticatedCustomerProvider implements CustomerProvider {

    private final JpaCustomerRepository customerRepository;

    @Override
    public Customer getAuthenticatedCustomer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return customerRepository.findByUsername(username)
                .orElseThrow(() -> new AuthenticatedCustomerNotFoundException("Authenticated customer not found"));
    }

    public UUID getCustomerId() {
        return getAuthenticatedCustomer().getId();
    }

    @Override
    public boolean isAdmin() {
        return getAuthenticatedCustomer().getRole() == Role.ADMIN;
    }
}

