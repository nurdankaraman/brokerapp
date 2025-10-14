package com.challenge.brokerapp.application.mapper;

import com.challenge.brokerapp.application.dto.response.AssetResponse;
import com.challenge.brokerapp.domain.model.entity.Asset;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AssetMapper {

    AssetResponse toDto(Asset asset);

    List<AssetResponse> toDtoList(List<Asset> assets);
}

