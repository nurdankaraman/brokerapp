package com.challenge.brokerapp.application.mapper;

import com.challenge.brokerapp.application.dto.request.CreateOrderRequest;
import com.challenge.brokerapp.application.dto.response.OrderResponse;
import com.challenge.brokerapp.domain.model.entity.Order;
import com.challenge.brokerapp.domain.vo.CreateOrderCommand;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderResponse toDto(Order order);

    CreateOrderCommand toVo(CreateOrderRequest request);
}

