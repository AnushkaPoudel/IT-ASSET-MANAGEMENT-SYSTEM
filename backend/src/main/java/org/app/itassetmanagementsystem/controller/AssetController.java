package org.app.itassetmanagementsystem.controller;

import lombok.Getter;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.service.AssetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @PostMapping
    public ResponseEntity<Asset> addAsset(@RequestBody Asset asset){
        Asset savedAsset = assetService.saveAsset(asset);
        return new ResponseEntity<>(savedAsset, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Asset>> getAllAssets(){

        return ResponseEntity.ok(assetService.getAllAssets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Asset> getAssetById(@PathVariable Long id){
        return ResponseEntity.ok(assetService.getAssetById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Asset> updateAsset(@PathVariable Long id, @RequestBody Asset asset){
        return ResponseEntity.ok(assetService.updateAsset(id, asset));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAsset(@PathVariable Long id){
        assetService.deleteAsset(id);
        return ResponseEntity.ok("Asset deleted successfully");
    }
    @PutMapping("/repair/start/{requestId}")
    public ResponseEntity<Asset> startRepair(@PathVariable Long requestId) {

        return ResponseEntity.ok(
                assetService.startRepair(requestId)
        );
    }
    @PutMapping("/repair/complete/{requestId}")
    public ResponseEntity<Asset> completeRepair(
            @PathVariable Long requestId) {

        return ResponseEntity.ok(
                assetService.completeRepair(requestId)
        );
    }
}
