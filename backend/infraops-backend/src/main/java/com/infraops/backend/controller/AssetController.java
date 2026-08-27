package com.infraops.backend.controller;

import com.infraops.backend.dto.CreateAssetRequest;
import com.infraops.backend.dto.UpdateAssetRequest;
import com.infraops.backend.entity.Asset;
import com.infraops.backend.service.AssetService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    public ResponseEntity<List<Asset>> findAll() {
        return ResponseEntity.ok(assetService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Asset> findById(@PathVariable Long id) {
        return ResponseEntity.ok(assetService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Asset> create(
            @Valid @RequestBody CreateAssetRequest request
    ) {
        Asset createdAsset = assetService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdAsset);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Asset> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAssetRequest request
    ) {
        return ResponseEntity.ok(
                assetService.update(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        assetService.delete(id);

        return ResponseEntity.noContent().build();
    }
}