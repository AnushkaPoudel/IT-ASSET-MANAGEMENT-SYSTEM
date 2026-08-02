package org.app.itassetmanagementsystem.repository;

import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.model.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {

    List<Asset> findAllByOrderByWarrantyExpiryAsc();

    List<Asset> findByStatus(AssetStatus status);

    boolean existsByAssetCode(String assetCode);

    boolean existsBySerialNumber(String serialNumber);

    Optional<Asset> findByAssetCode(String assetCode);

    Optional<Asset> findBySerialNumber(String serialNumber);

    long countByStatus(AssetStatus status);

    long count();
}