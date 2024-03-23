package com.futuredyme.ServiceLayers.Dto.Generic;

import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Physical.Asset.AssetClosure;
import com.futuredyme.Data.Generic.Physical.Asset.AssetType;

import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link Asset}
 */
@GenerateZodSchema
public record AssetDto(Long id, String name, Long assetTypeId, String assetTypeName, boolean assetTypeIsMoveable,
                       Long ownerId, Integer distanceFromRoot,
                       List<AssetRoleWorkTaskSuitabilityDto> assetRoleWorkTaskSuitabilities) implements Serializable, DtoWrapper<Asset, AssetDto> {

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "getId = " + id + ", " +
                "name = " + name + ", " +
                "assetTypeId = " + assetTypeId + ", " +
                "assetTypeName = " + assetTypeName + ", " +
                "assetTypeIsMoveable = " + assetTypeIsMoveable + ", " +
                "ownerId = " + ownerId + ")";
    }

    public static AssetDto extract(@NotNull Asset asset) {
        AssetType assetType = asset.getAssetType();
        List<AssetClosure> closuresAsChild = asset.getClosuresAsChild();
        AssetClosure assetClosure = closuresAsChild.get(closuresAsChild.size() - 1);
        Integer distanceFromRoot = assetClosure.getDepth();
        List<AssetRoleWorkTaskSuitabilityDto> list = asset.getAssetRoleWorkTaskSuitabilities().stream().map(AssetRoleWorkTaskSuitabilityDto::extract).toList();
        return new AssetDto(
                asset.getId(),
                asset.getName(),
                assetType.getId(),
                assetType.getName(),
                assetType.getMoveable(),
                asset.getOwner().getId(),
                distanceFromRoot,
                list
        );
    }

    @Override
    public Long getId() {
        return id();
    }

    @Override
    public AssetDto unWrapDto() {
        return this;
    }
}