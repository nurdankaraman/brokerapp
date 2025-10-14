package com.challenge.brokerapp.infrastructure.persistence;


import com.challenge.brokerapp.domain.model.entity.Asset;
import com.challenge.brokerapp.domain.repository.AssetRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaAssetRepository extends JpaRepository<Asset, UUID>, AssetRepository {
    @Override
    Optional<Asset> findByCustomerIdAndAssetName(UUID customerId, String assetName);

    @Override
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Asset a WHERE a.customerId = :customerId AND a.assetName = :assetName")
    Optional<Asset> findForUpdate(UUID customerId, String assetName);

    @Override
    Asset save(Asset asset);


}