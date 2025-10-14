package com.challenge.brokerapp.domain.repository;

import com.challenge.brokerapp.domain.model.entity.Order;
import com.challenge.brokerapp.domain.model.enums.OrderStatus;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    List<Order> findByCustomerIdAndCreateDateBetween(UUID customerId, OffsetDateTime start, OffsetDateTime end);

    Order save(Order order);

    Optional<Order> findById(UUID orderId);

    List<Order> findByStatus(OrderStatus status);

}
