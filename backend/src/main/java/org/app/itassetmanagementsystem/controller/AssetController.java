package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
import org.app.itassetmanagementsystem.dto.request.AssetRequestDTO;
import org.app.itassetmanagementsystem.dto.response.AssetResponseDTO;
import org.app.itassetmanagementsystem.mapper.AssetMapper;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.service.AssetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assets")
public class AssetController {

    private final AssetService assetService;
    private final AssetMapper assetMapper;

    public AssetController(AssetService assetService, AssetMapper assetMapper) {
        this.assetService = assetService;
        this.assetMapper = assetMapper;
    }

    @PostMapping
    public ResponseEntity<AssetResponseDTO> addAsset(
            @Valid @RequestBody AssetRequestDTO assetRequestDTO) {

        Asset asset = assetMapper.toEntity(assetRequestDTO);
        Asset savedAsset = assetService.saveAsset(asset);

        return new ResponseEntity<>(
                assetMapper.toResponseDTO(savedAsset),
                HttpStatus.CREATED
        );
    }

    @GetMapping
    public ResponseEntity<List<AssetResponseDTO>> getAllAssets() {

        List<Asset> assets = assetService.getAllAssets();

        return ResponseEntity.ok(
                assetMapper.toResponseDTOList(assets)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssetResponseDTO> getAssetById(
            @PathVariable Long id) {

        Asset asset = assetService.getAssetById(id);

        return ResponseEntity.ok(
                assetMapper.toResponseDTO(asset)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssetResponseDTO> updateAsset(
            @PathVariable Long id,
            @Valid @RequestBody AssetRequestDTO assetRequestDTO) {

        Asset asset = assetMapper.toEntity(assetRequestDTO);

        Asset updatedAsset = assetService.updateAsset(id, asset);

        return ResponseEntity.ok(
                assetMapper.toResponseDTO(updatedAsset)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAsset(@PathVariable Long id) {

        assetService.deleteAsset(id);

        return ResponseEntity.ok("Asset deleted successfully.");
    }

    @PutMapping("/repair/start/{requestId}")
    public ResponseEntity<AssetResponseDTO> startRepair(
            @PathVariable Long requestId) {

        Asset repairedAsset = assetService.startRepair(requestId);

        return ResponseEntity.ok(
                assetMapper.toResponseDTO(repairedAsset)
        );
    }

    @PutMapping("/repair/complete/{requestId}")
    public ResponseEntity<AssetResponseDTO> completeRepair(
            @PathVariable Long requestId) {

        Asset repairedAsset = assetService.completeRepair(requestId);

        return ResponseEntity.ok(
                assetMapper.toResponseDTO(repairedAsset)
        );
    }
}