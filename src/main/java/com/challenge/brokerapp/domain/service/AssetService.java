package com.challenge.brokerapp.domain.service;

import com.challenge.brokerapp.domain.exception.InsufficientBalanceException;
import com.challenge.brokerapp.domain.model.entity.Asset;
import com.challenge.brokerapp.domain.vo.AssetReservation;
import com.challenge.brokerapp.infrastructure.persistence.JpaAssetRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AssetService {

    private final JpaAssetRepository assetRepository;

    private Asset getAssetForUpdate(UUID customerId, String assetName) {
        return assetRepository.findForUpdate(customerId, assetName)
                .orElseThrow(() -> new IllegalStateException(
                        "Asset not found for customer " + customerId + " and asset " + assetName
                ));
    }

    @Transactional
    public void reserveAssetForOrder(UUID customerId, String assetName, BigDecimal amount) {
        Asset asset = getAssetForUpdate(customerId, assetName);

        if (asset.getUsableSize().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient usable size for asset: " + assetName);
        }
        asset.setUsableSize(asset.getUsableSize().subtract(amount));
        assetRepository.save(asset);
    }

    @Transactional
    public void ensureAssetExists(UUID customerId, String assetName) {
        assetRepository.findByCustomerIdAndAssetName(customerId, assetName)
                .orElseGet(() -> assetRepository.save(
                        Asset.builder()
                                .customerId(customerId)
                                .assetName(assetName)
                                .size(BigDecimal.ZERO)
                                .usableSize(BigDecimal.ZERO)
                                .build()
                ));
    }

    @Transactional
    public void rollbackReservation(AssetReservation reservation) {
        Asset asset = getAssetForUpdate(reservation.customerId(), reservation.assetName());
        asset.setUsableSize(asset.getUsableSize().add(reservation.amount()));
        assetRepository.save(asset);
    }

    @Transactional
    public void increaseAssetSize(UUID customerId, String assetName, BigDecimal amount) {
        Asset asset = getAssetForUpdate(customerId, assetName);
        asset.setSize(asset.getSize().add(amount));
        asset.setUsableSize(asset.getUsableSize().add(amount));
        assetRepository.save(asset);
    }

    @Transactional
    public void decreaseAssetSize(UUID customerId, String assetName, BigDecimal amount) {
        Asset asset = getAssetForUpdate(customerId, assetName);

        if (asset.getUsableSize().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Not enough usable size for asset: " + assetName);
        }

        asset.setSize(asset.getSize().subtract(amount));
        asset.setUsableSize(asset.getUsableSize().subtract(amount));
        assetRepository.save(asset);
    }
}
