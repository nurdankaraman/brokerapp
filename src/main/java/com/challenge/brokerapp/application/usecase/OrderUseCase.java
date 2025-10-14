package com.challenge.brokerapp.application.usecase;


import com.challenge.brokerapp.application.dto.request.CreateOrderRequest;
import com.challenge.brokerapp.application.dto.response.OrderResponse;
import com.challenge.brokerapp.application.mapper.OrderMapper;
import com.challenge.brokerapp.domain.exception.OrderNotFoundException;
import com.challenge.brokerapp.domain.model.entity.Order;
import com.challenge.brokerapp.domain.model.enums.OrderSide;
import com.challenge.brokerapp.domain.model.enums.OrderStatus;
import com.challenge.brokerapp.domain.service.AssetService;
import com.challenge.brokerapp.domain.service.OrderService;
import com.challenge.brokerapp.domain.vo.AssetReservation;
import com.challenge.brokerapp.infrastructure.security.AuthenticatedCustomerProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static com.challenge.brokerapp.common.Constants.ASSET_TRY;
import static com.challenge.brokerapp.domain.rules.OrderCancellationRule.validateCancelable;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderUseCase {

    private final OrderService orderService;
    private final AssetService assetService;
    private final OrderMapper orderMapper;
    private final AuthenticatedCustomerProvider authenticatedCustomerProvider;


    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, UUID authenticatedCustomerId) {
        log.info("Creating order for customer: {}", request.getCustomerId());

        var command = orderMapper.toVo(request).withCustomerId(authenticatedCustomerId);

        BigDecimal amountToReserve = command.side() == OrderSide.BUY ? command.price().multiply(command.size()) : command.size();

        String assetNameToReserve = command.side() == OrderSide.BUY ? ASSET_TRY : command.assetName();

        assetService.reserveAssetForOrder(command.customerId(), assetNameToReserve, amountToReserve);

        Order order = orderService.createOrder(command);

        return orderMapper.toDto(order);
    }

    @Transactional
    public void cancelOrder(UUID orderId, UUID customerId) {
        Order order = orderService.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

        if (!authenticatedCustomerProvider.isAdmin() && !order.getCustomerId().equals(customerId)) {
            throw new AccessDeniedException("User not allowed to cancel this order.");
        }

        validateCancelable(order);

        AssetReservation reservation = AssetReservation.builder()
                .customerId(order.getCustomerId())
                .assetName(order.getOrderSide() == OrderSide.BUY ? ASSET_TRY : order.getAssetName())
                .amount(order.getOrderSide() == OrderSide.BUY
                        ? order.getPrice().multiply(order.getSize())
                        : order.getSize())
                .build();

        assetService.rollbackReservation(reservation);

        order.setStatus(OrderStatus.CANCELED);
        orderService.saveOrder(order);
    }

    public List<OrderResponse> listOrders(UUID customerId, OffsetDateTime from, OffsetDateTime to) {
        var orders = orderService.findOrdersByCustomerAndDateRange(customerId, from, to);
        return orders.stream().map(orderMapper::toDto).toList();
    }
}
