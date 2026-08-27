package com.infraops.backend.dto;

import com.infraops.backend.entity.AssetStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateAssetRequest(

        @NotBlank(message = "O nome do asset é obrigatório")
        String name,

        @NotBlank(message = "O hostname do asset é obrigatório")
        String hostname,

        String ipAddress,

        String macAddress,

        @NotNull(message = "O tipo do asset é obrigatório")
        Long assetTypeId,

        @NotNull(message = "A localização do asset é obrigatória")
        Long locationId,

        String operatingSystem,

        @NotNull(message = "O status do asset é obrigatório")
        AssetStatus status,

        Long responsibleUserId

) {
}