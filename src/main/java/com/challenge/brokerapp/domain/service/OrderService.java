package com.challenge.brokerapp.domain.service;


import com.challenge.brokerapp.domain.model.entity.Order;
import com.challenge.brokerapp.domain.model.enums.OrderSide;
import com.challenge.brokerapp.domain.model.enums.OrderStatus;
import com.challenge.brokerapp.domain.vo.CreateOrderCommand;
import com.challenge.brokerapp.infrastructure.persistence.JpaOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import static com.challenge.brokerapp.common.Constants.ASSET_TRY;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final JpaOrderRepository orderRepository;
    private final AssetService assetService;

    public Order createOrder(CreateOrderCommand command) {

        orderHandlers.get(command.side()).accept(command);

        Order order = Order.builder().customerId(command.customerId()).assetName(command.assetName()).orderSide(command.side()).size(command.size()).price(command.price()).status(OrderStatus.PENDING).build();

        return orderRepository.save(order);
    }

    private final Map<OrderSide, Consumer<CreateOrderCommand>> orderHandlers = Map.of(OrderSide.BUY, this::handleBuyOrderCommand, OrderSide.SELL, this::handleSellOrderCommand);

    private void handleBuyOrderCommand(CreateOrderCommand command) {
        BigDecimal totalPrice = command.price().multiply(command.size());
        assetService.reserveAssetForOrder(command.customerId(), ASSET_TRY, totalPrice);
        assetService.ensureAssetExists(command.customerId(), command.assetName());
    }

    private void handleSellOrderCommand(CreateOrderCommand command) {
        assetService.reserveAssetForOrder(command.customerId(), command.assetName(), command.size());
    }

    @Transactional(readOnly = true)
    public Optional<Order> findById(UUID orderId) {
        return orderRepository.findById(orderId);
    }

    public void saveOrder(Order order) {
        orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<Order> findOrdersByCustomerAndDateRange(UUID customerId, OffsetDateTime from, OffsetDateTime to) {
        return orderRepository.findByCustomerIdAndCreateDateBetween(customerId, from, to);
    }

    @Transactional(readOnly = true)
    public List<Order> findByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
}
