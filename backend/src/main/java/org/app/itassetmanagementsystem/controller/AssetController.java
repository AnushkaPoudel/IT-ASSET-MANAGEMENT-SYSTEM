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

    public AssetController(
            AssetService assetService,
            AssetMapper assetMapper) {

        this.assetService = assetService;
        this.assetMapper = assetMapper;
    }

    @PostMapping
    public ResponseEntity<AssetResponseDTO> addAsset(
            @Valid @RequestBody AssetRequestDTO assetRequestDTO) {

        Asset asset = assetMapper.toEntity(assetRequestDTO);

        Asset savedAsset = assetService.saveAsset(asset);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assetMapper.toResponseDTO(savedAsset));
    }

    @GetMapping
    public ResponseEntity<List<AssetResponseDTO>> getAllAssets() {

        return ResponseEntity.ok(
                assetMapper.toResponseDTOList(
                        assetService.getAllAssets()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssetResponseDTO> getAssetById(
            @PathVariable Long id) {

        Asset asset = assetService.getAssetById(id);

        return ResponseEntity.ok(
                assetMapper.toResponseDTO(asset));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssetResponseDTO> updateAsset(
            @PathVariable Long id,
            @Valid @RequestBody AssetRequestDTO assetRequestDTO) {

        Asset asset = assetMapper.toEntity(assetRequestDTO);

        Asset updatedAsset = assetService.updateAsset(id, asset);

        return ResponseEntity.ok(
                assetMapper.toResponseDTO(updatedAsset));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(
            @PathVariable Long id) {

        assetService.deleteAsset(id);

        return ResponseEntity.noContent().build();
    }

}