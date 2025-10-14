package com.challenge.brokerapp.application.usecase;

import com.challenge.brokerapp.domain.model.entity.Order;
import com.challenge.brokerapp.domain.model.enums.OrderSide;
import com.challenge.brokerapp.domain.model.enums.OrderStatus;
import com.challenge.brokerapp.domain.service.AssetService;
import com.challenge.brokerapp.domain.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import static com.challenge.brokerapp.common.Constants.ASSET_TRY;


@Service
@RequiredArgsConstructor
public class AdminOrderMatchUseCase {

    private final OrderService orderService;
    private final AssetService assetService;

    @Transactional
    public void matchPendingOrders() {
        List<Order> pendingOrders = orderService.findByStatus(OrderStatus.PENDING);

        for (Order order : pendingOrders) {
            if (order.getOrderSide() == OrderSide.BUY) {
                BigDecimal boughtAmount = order.getSize();
                assetService.increaseAssetSize(order.getCustomerId(), order.getAssetName(), boughtAmount);

                BigDecimal totalCost = order.getPrice().multiply(order.getSize());
                assetService.decreaseAssetSize(order.getCustomerId(), ASSET_TRY, totalCost);

            } else if (order.getOrderSide() == OrderSide.SELL) {
                BigDecimal soldAmount = order.getSize();
                assetService.decreaseAssetSize(order.getCustomerId(), order.getAssetName(), soldAmount);

                BigDecimal totalRevenue = order.getPrice().multiply(order.getSize());
                assetService.increaseAssetSize(order.getCustomerId(), ASSET_TRY, totalRevenue);
            }

            order.setStatus(OrderStatus.MATCHED);
            orderService.saveOrder(order);
        }
    }
}