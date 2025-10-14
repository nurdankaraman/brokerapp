package com.challenge.brokerapp.domain.repository;

import com.challenge.brokerapp.domain.model.entity.Asset;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssetRepository {
    Optional<Asset> findByCustomerIdAndAssetName(UUID customerId, String assetName);

    Optional<Asset> findForUpdate(UUID customerId, String assetName);

    List<Asset> findByCustomerId(UUID customerId);

    Asset save(Asset asset);
}