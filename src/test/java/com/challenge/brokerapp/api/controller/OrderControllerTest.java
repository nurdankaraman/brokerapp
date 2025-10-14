package com.challenge.brokerapp.api.controller;

import com.challenge.brokerapp.application.dto.request.CreateOrderRequest;
import com.challenge.brokerapp.application.dto.response.OrderResponse;
import com.challenge.brokerapp.application.usecase.OrderUseCase;
import com.challenge.brokerapp.infrastructure.security.AuthenticatedCustomerProvider;
import com.challenge.brokerapp.util.DateTimeUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @InjectMocks
    private OrderController orderController;
    @Mock
    private OrderUseCase orderUseCase;
    @Mock
    private AuthenticatedCustomerProvider authenticatedCustomerProvider;

    @Test
    void test_shouldCreateOrder() {
        UUID customerId = UUID.randomUUID();
        CreateOrderRequest request = CreateOrderRequest.builder().build();
        OrderResponse mockResponse = OrderResponse.builder().build();

        when(authenticatedCustomerProvider.getCustomerId()).thenReturn(customerId);
        when(orderUseCase.createOrder(request, customerId)).thenReturn(mockResponse);

        ResponseEntity<OrderResponse> response = orderController.createOrder(request);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isEqualTo(mockResponse);

        verify(orderUseCase).createOrder(request, customerId);
    }

    @Test
    void test_shouldCancelOrder() {
        UUID customerId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();

        when(authenticatedCustomerProvider.getCustomerId()).thenReturn(customerId);

        ResponseEntity<Void> response = orderController.cancelOrder(orderId);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNull();

        verify(orderUseCase).cancelOrder(orderId, customerId);
    }

    @Test
    void test_shouldListOrdersBetweenDates() {
        UUID customerId = UUID.randomUUID();
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 1, 31);
        OffsetDateTime fromDateTime = DateTimeUtils.toStartOfDayOffset(from);
        OffsetDateTime toDateTime = DateTimeUtils.toEndOfDayOffset(to);

        List<OrderResponse> mockOrders = List.of(new OrderResponse(), new OrderResponse());

        when(authenticatedCustomerProvider.getCustomerId()).thenReturn(customerId);
        when(orderUseCase.listOrders(customerId, fromDateTime, toDateTime)).thenReturn(mockOrders);

        ResponseEntity<List<OrderResponse>> response = orderController.listOrders(from, to);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).containsExactlyElementsOf(mockOrders);

        verify(orderUseCase).listOrders(customerId, fromDateTime, toDateTime);
    }
}
