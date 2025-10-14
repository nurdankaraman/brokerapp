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
import com.challenge.brokerapp.domain.vo.CreateOrderCommand;
import com.challenge.brokerapp.infrastructure.security.AuthenticatedCustomerProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.challenge.brokerapp.common.Constants.ASSET_TRY;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderUseCaseTest {
    @InjectMocks
    private OrderUseCase orderUseCase;
    @Mock
    private OrderService orderService;
    @Mock
    private AssetService assetService;
    @Mock
    private OrderMapper orderMapper;
    @Mock
    private AuthenticatedCustomerProvider authenticatedCustomerProvider;

    UUID orderId = UUID.randomUUID();
    UUID customerId = UUID.randomUUID();
    UUID otherCustomerId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        orderUseCase = new OrderUseCase(orderService, assetService, orderMapper, authenticatedCustomerProvider);
    }

    @Test
    void test_createOrder_shouldReserveAssetsAndCreateOrder() {
        CreateOrderRequest request = mock(CreateOrderRequest.class);
        when(request.getCustomerId()).thenReturn(customerId);

        UUID authenticatedCustomerId = UUID.randomUUID();

        CreateOrderCommand voBase = new CreateOrderCommand(null, "USD",
                OrderSide.BUY,
                new BigDecimal("100"),
                new BigDecimal("2")
        );
        CreateOrderCommand vo = voBase.withCustomerId(authenticatedCustomerId);
        when(orderMapper.toVo(request)).thenReturn(voBase);

        Order createdOrder = mock(Order.class);
        OrderResponse orderResponse = mock(OrderResponse.class);
        when(orderService.createOrder(vo)).thenReturn(createdOrder);
        when(orderMapper.toDto(createdOrder)).thenReturn(orderResponse);

        OrderResponse result = orderUseCase.createOrder(request, authenticatedCustomerId);

        BigDecimal expectedAmount = new BigDecimal("100").multiply(new BigDecimal("2"));
        verify(assetService).reserveAssetForOrder(authenticatedCustomerId, ASSET_TRY, expectedAmount);
        verify(orderService).createOrder(vo);
        verify(orderMapper).toDto(createdOrder);

        assertEquals(orderResponse, result);
    }

    @Test
    void test_cancelOrder_shouldThrow_whenOrderNotFound() {
        when(orderService.findById(orderId)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> {
            orderUseCase.cancelOrder(orderId, customerId);
        });
    }

    @Test
    void test_cancelOrder_shouldThrowAccessDenied_whenNotAdminAndCustomerMismatch() {
        Order order = mock(Order.class);
        when(order.getCustomerId()).thenReturn(otherCustomerId);

        when(orderService.findById(orderId)).thenReturn(Optional.of(order));
        when(authenticatedCustomerProvider.isAdmin()).thenReturn(false);

        assertThrows(AccessDeniedException.class, () -> {
            orderUseCase.cancelOrder(orderId, customerId);
        });
    }

    @Test
    void test_cancelOrder_shouldRollbackReservationAndCancelOrder_whenValid() {
        Order order = Order.builder().customerId(customerId)
                .orderSide(OrderSide.BUY)
                .assetName("USD")
                .price(new BigDecimal("50"))
                .size(new BigDecimal("3"))
                .status(OrderStatus.PENDING).build(); ;

        when(orderService.findById(orderId)).thenReturn(Optional.of(order));
        when(authenticatedCustomerProvider.isAdmin()).thenReturn(false);
        orderUseCase.cancelOrder(orderId, customerId);

        ArgumentCaptor<AssetReservation> captor = ArgumentCaptor.forClass(AssetReservation.class);
        verify(assetService).rollbackReservation(captor.capture());

        AssetReservation reservation = captor.getValue();
        assertEquals(customerId, reservation.customerId());
        assertEquals(ASSET_TRY, reservation.assetName());
        assertEquals(new BigDecimal("150"), reservation.amount());
        assertEquals(OrderStatus.CANCELED, order.getStatus());
        verify(orderService).saveOrder(order);
    }

    @Test
    void test_listOrders_shouldReturnMappedOrderResponses() {
        OffsetDateTime from = OffsetDateTime.now().minusDays(1);
        OffsetDateTime to = OffsetDateTime.now();

        Order order1 = mock(Order.class);
        Order order2 = mock(Order.class);

        when(orderService.findOrdersByCustomerAndDateRange(customerId, from, to))
                .thenReturn(List.of(order1, order2));

        OrderResponse response1 = mock(OrderResponse.class);
        OrderResponse response2 = mock(OrderResponse.class);

        when(orderMapper.toDto(order1)).thenReturn(response1);
        when(orderMapper.toDto(order2)).thenReturn(response2);

        List<OrderResponse> results = orderUseCase.listOrders(customerId, from, to);

        assertEquals(2, results.size());
        assertTrue(results.contains(response1));
        assertTrue(results.contains(response2));
    }
}
