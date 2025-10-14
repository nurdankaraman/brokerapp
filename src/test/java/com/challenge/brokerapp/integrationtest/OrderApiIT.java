package com.challenge.brokerapp.integrationtest;

import com.challenge.brokerapp.application.dto.request.CreateOrderRequest;
import com.challenge.brokerapp.application.dto.response.OrderResponse;
import com.challenge.brokerapp.domain.model.entity.Customer;
import com.challenge.brokerapp.domain.model.entity.Order;
import com.challenge.brokerapp.domain.model.enums.OrderSide;
import com.challenge.brokerapp.domain.model.enums.OrderStatus;
import com.challenge.brokerapp.domain.model.enums.Role;
import com.challenge.brokerapp.infrastructure.persistence.JpaAssetRepository;
import com.challenge.brokerapp.infrastructure.persistence.JpaCustomerRepository;
import com.challenge.brokerapp.infrastructure.persistence.JpaOrderRepository;
import com.challenge.brokerapp.integrationtest.common.AbstractIntegrationTest;
import com.challenge.brokerapp.integrationtest.config.TestRestTemplateConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.challenge.brokerapp.integrationtest.common.Constants.*;
import static com.challenge.brokerapp.integrationtest.dtobuilder.TestDataBuilder.getAsset;
import static com.challenge.brokerapp.integrationtest.dtobuilder.TestDataBuilder.getCreateOrderRequest;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestRestTemplateConfig.class)
class OrderApiIT extends AbstractIntegrationTest {

    @LocalServerPort
    private int port;
    @Autowired
    private JpaAssetRepository assetRepository;
    @Autowired
    private JpaOrderRepository orderRepository;
    @Autowired
    private JpaCustomerRepository customerRepository;
    @Autowired
    private RestTemplate restTemplate;
    private String baseUrl;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        assetRepository.deleteAll();
        orderRepository.deleteAll();
        customerRepository.deleteAll();
        customerId = customerRepository.save(Customer.builder().username("admin").password("admin123").role(Role.ADMIN).build()).getId();
        baseUrl = LOCAL_HOST + port + ORDER_ENDPOINT;
        assetRepository.saveAll(List.of(getAsset(customerId, ASSET_NAME_TRY, 500, 500), getAsset(customerId, ASSET_NAME_ING, 500, 1000)));
    }

    @Test
    void test_create_order() {
        CreateOrderRequest request = getCreateOrderRequest(customerId, "100.0", "1.99", OrderSide.BUY);

        ResponseEntity<OrderResponse> response = callOrderCreateApi(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        OrderResponse created = response.getBody();
        assertThat(created).isNotNull();
        assertThat(created.getCustomerId()).isEqualTo(request.getCustomerId());
        assertThat(created.getSize()).isEqualByComparingTo(request.getSize());
        assertThat(created.getAssetName()).isEqualTo(request.getAssetName());
        assertThat(created.getPrice()).isEqualByComparingTo(request.getPrice());
        assertThat(created.getOrderSide()).isEqualTo(request.getSide());

        Optional<Order> orderId = orderRepository.findById(created.getId());
        assertThat(orderId).isPresent();
        assertThat(orderId.get().getCreateDate()).isNotNull();
        assertThat(orderId.get().getCreateDate()).isBeforeOrEqualTo(OffsetDateTime.now());
    }


    @Test
    void test_list_orders_by_date_range() {
        test_create_order();

        ResponseEntity<OrderResponse[]> response = callListApi();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        OrderResponse[] orders = response.getBody();
        assertThat(orders).isNotNull();
        List<Order> ordersFromDb = orderRepository.findAll();
        assertThat(ordersFromDb).hasSizeGreaterThan(0);
        assertThat(ordersFromDb).extracting("id").contains(orders[0].getId());

    }

    @Test
    void test_cancel_order() {
        test_create_order();
        Order order = orderRepository.findAll().getFirst();

        ResponseEntity<Void> cancelResponse = callCancelApi(order.getId());

        assertThat(cancelResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        Order cancelledOrder = orderRepository.findById(order.getId()).orElseThrow();
        assertThat(cancelledOrder.getStatus()).isEqualTo(OrderStatus.CANCELED);
    }

    private ResponseEntity<Void> callCancelApi(UUID orderId) {
        String cancelUrl = baseUrl + "/" + orderId;
        HttpHeaders cancelHeaders = new HttpHeaders();
        cancelHeaders.setBasicAuth("admin", "admin123");
        HttpEntity<Void> cancelRequest = new HttpEntity<>(cancelHeaders);
        return restTemplate.exchange(cancelUrl, HttpMethod.DELETE, cancelRequest, Void.class);
    }

    private ResponseEntity<OrderResponse[]> callListApi() {
        String url = String.format("%s?customerId=%s&from=%s&to=%s", baseUrl, CUSTOMER_ID, FROM, TO);
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("admin", "admin123");
        HttpEntity<Void> httpEntity = new HttpEntity<>(headers);
        return restTemplate.exchange(url, HttpMethod.GET, httpEntity, OrderResponse[].class);
    }

    private ResponseEntity<OrderResponse> callOrderCreateApi(CreateOrderRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth("admin", "admin123");
        HttpEntity<CreateOrderRequest> httpEntity = new HttpEntity<>(request, headers);
        return restTemplate.postForEntity(baseUrl, httpEntity, OrderResponse.class);
    }

}