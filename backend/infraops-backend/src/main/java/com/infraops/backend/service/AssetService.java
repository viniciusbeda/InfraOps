package com.infraops.backend.service;

import com.infraops.backend.dto.CreateAssetRequest;
import com.infraops.backend.dto.UpdateAssetRequest;
import com.infraops.backend.entity.Asset;
import com.infraops.backend.entity.AssetType;
import com.infraops.backend.entity.Location;
import com.infraops.backend.entity.User;
import com.infraops.backend.repository.AssetRepository;
import com.infraops.backend.repository.AssetTypeRepository;
import com.infraops.backend.repository.LocationRepository;
import com.infraops.backend.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssetService {

    private final AssetRepository assetRepository;
    private final AssetTypeRepository assetTypeRepository;
    private final LocationRepository locationRepository;
    private final UserRepository userRepository;

    public AssetService(
            AssetRepository assetRepository,
            AssetTypeRepository assetTypeRepository,
            LocationRepository locationRepository,
            UserRepository userRepository
    ) {
        this.assetRepository = assetRepository;
        this.assetTypeRepository = assetTypeRepository;
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
    }

    public List<Asset> findAll() {
        return assetRepository.findAll();
    }

    public Asset findById(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Asset não encontrado: " + id
                        )
                );
    }

    public Asset create(CreateAssetRequest request) {

        validateHostname(request.hostname());

        AssetType assetType = assetTypeRepository.findById(request.assetTypeId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Tipo de asset não encontrado: "
                                        + request.assetTypeId()
                        )
                );

        Location location = locationRepository.findById(request.locationId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Localização não encontrada: "
                                        + request.locationId()
                        )
                );

        User responsibleUser = null;

        if (request.responsibleUserId() != null) {
            responsibleUser = userRepository.findById(request.responsibleUserId())
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Usuário responsável não encontrado: "
                                            + request.responsibleUserId()
                            )
                    );
        }

        Asset asset = new Asset(
                request.name(),
                request.hostname(),
                request.ipAddress(),
                request.macAddress(),
                assetType,
                location,
                request.operatingSystem(),
                request.status(),
                responsibleUser
        );

        return assetRepository.save(asset);
    }

    public Asset update(Long id, UpdateAssetRequest request) {

        Asset asset = findById(id);

        validateHostnameForUpdate(id, request.hostname());

        AssetType assetType = assetTypeRepository.findById(request.assetTypeId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Tipo de asset não encontrado: "
                                        + request.assetTypeId()
                        )
                );

        Location location = locationRepository.findById(request.locationId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Localização não encontrada: "
                                        + request.locationId()
                        )
                );

        User responsibleUser = null;

        if (request.responsibleUserId() != null) {
            responsibleUser = userRepository.findById(request.responsibleUserId())
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Usuário responsável não encontrado: "
                                            + request.responsibleUserId()
                            )
                    );
        }

        asset.setName(request.name());
        asset.setHostname(request.hostname());
        asset.setIpAddress(request.ipAddress());
        asset.setMacAddress(request.macAddress());
        asset.setAssetType(assetType);
        asset.setLocation(location);
        asset.setOperatingSystem(request.operatingSystem());
        asset.setStatus(request.status());
        asset.setResponsibleUser(responsibleUser);

        return assetRepository.save(asset);
    }

    public void delete(Long id) {
        Asset asset = findById(id);

        assetRepository.delete(asset);
    }

    private void validateHostname(String hostname) {

        if (hostname != null
                && assetRepository.existsByHostname(hostname)) {

            throw new IllegalArgumentException(
                    "Já existe um asset com o hostname: " + hostname
            );
        }
    }

    private void validateHostnameForUpdate(
            Long id,
            String hostname
    ) {

        if (hostname == null) {
            return;
        }

        assetRepository.findByHostname(hostname)
                .ifPresent(existingAsset -> {

                    if (!existingAsset.getId().equals(id)) {

                        throw new IllegalArgumentException(
                                "Já existe um asset com o hostname: "
                                        + hostname
                        );
                    }
                });
    }
}