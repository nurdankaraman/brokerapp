package com.challenge.brokerapp.infrastructure.persistence;


import com.challenge.brokerapp.domain.model.entity.Order;
import com.challenge.brokerapp.domain.model.enums.OrderStatus;
import com.challenge.brokerapp.domain.repository.OrderRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaOrderRepository extends JpaRepository<Order, UUID>, OrderRepository {
    @Override
    List<Order> findByCustomerIdAndCreateDateBetween(UUID customerId, OffsetDateTime start, OffsetDateTime end);

    @Override
    Optional<Order> findById(UUID orderId);

    @Override
    Order save(Order order);

    @Override
    List<Order> findByStatus(OrderStatus status);
}

