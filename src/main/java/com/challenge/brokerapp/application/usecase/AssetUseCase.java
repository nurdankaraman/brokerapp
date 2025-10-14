package com.challenge.brokerapp.application.usecase;

import com.challenge.brokerapp.application.dto.response.AssetResponse;
import com.challenge.brokerapp.application.mapper.AssetMapper;
import com.challenge.brokerapp.domain.model.entity.Asset;
import com.challenge.brokerapp.domain.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssetUseCase {

    private final AssetRepository assetRepository;
    private final AssetMapper assetMapper;

    public List<AssetResponse> getAssetsByCustomer(UUID customerId) {
        List<Asset> assets = assetRepository.findByCustomerId(customerId);
        return assetMapper.toDtoList(assets);
    }
}
