package com.challenge.brokerapp.integrationtest;

import com.challenge.brokerapp.application.dto.request.CreateOrderRequest;
import com.challenge.brokerapp.domain.model.entity.Asset;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static com.challenge.brokerapp.integrationtest.common.Constants.*;
import static com.challenge.brokerapp.integrationtest.dtobuilder.TestDataBuilder.getAsset;
import static com.challenge.brokerapp.integrationtest.dtobuilder.TestDataBuilder.getCreateOrderRequest;
import static org.assertj.core.api.Assertions.assertThat;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestRestTemplateConfig.class)
class AdminOrderMatchApiIT extends AbstractIntegrationTest {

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

    private UUID customerId;


    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        assetRepository.deleteAll();
        customerRepository.deleteAll();

        customerId = customerRepository.save(Customer.builder().username("admin").password("admin123").role(Role.ADMIN).build()).getId();
        assetRepository.saveAll(List.of(getAsset(customerId, ASSET_NAME_TRY, 1000, 1000), getAsset(customerId, ASSET_NAME_ING, 100, 100)));
    }

    @Test
    void test_admin_match_pending_orders() {
        CreateOrderRequest buyOrderReq = getCreateOrderRequest(customerId, "10", "2.0", OrderSide.BUY);
        callOrderCreateApi(buyOrderReq);

        CreateOrderRequest sellOrderReq = getCreateOrderRequest(customerId, "5", "1.0", OrderSide.SELL);
        callOrderCreateApi(sellOrderReq);

        callMatchOrderApi();
        Asset tryAsset = assetRepository.findByCustomerIdAndAssetName(customerId, ASSET_NAME_TRY).orElseThrow();
        Asset ingAsset = assetRepository.findByCustomerIdAndAssetName(customerId, ASSET_NAME_ING).orElseThrow();

        assertThat(tryAsset.getUsableSize()).isLessThan(new BigDecimal("1000"));
        assertThat(ingAsset.getSize()).isGreaterThan(new BigDecimal("100"));

        assertThat(ingAsset.getUsableSize()).isLessThanOrEqualTo(new BigDecimal("100"));

        List<Order> orders = orderRepository.findAll();
        assertThat(orders).isNotEmpty();
        assertThat(orders).allMatch(o -> o.getStatus() == OrderStatus.MATCHED);
    }

    private void callMatchOrderApi() {
        String matchUrl = LOCAL_HOST + port + MATCH_ENDPOINT;
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("admin", "admin123");
        HttpEntity<Void> request = new HttpEntity<>(headers);
        ResponseEntity<Void> response = restTemplate.exchange(matchUrl, HttpMethod.POST, request, Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    private void callOrderCreateApi(CreateOrderRequest request) {
        String orderUrl = LOCAL_HOST + port + ORDER_ENDPOINT;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth("admin", "admin123");
        HttpEntity<CreateOrderRequest> httpEntity = new HttpEntity<>(request, headers);
        restTemplate.postForEntity(orderUrl, httpEntity, Object.class);
    }
}
