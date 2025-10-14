package com.challenge.brokerapp.api.controller;

import com.challenge.brokerapp.application.usecase.AdminOrderMatchUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AdminOrderControllerTest {

    @InjectMocks
    private AdminOrderController controller;

    @Mock
    private AdminOrderMatchUseCase adminOrderMatchUseCase;

    @Test
    void test_matchPendingOrders_callsUseCaseAndReturnsOk() {
        ResponseEntity<Void> response = controller.matchPendingOrders();
        verify(adminOrderMatchUseCase).matchPendingOrders();
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertThat(response.getBody()).isNull();
    }
}
