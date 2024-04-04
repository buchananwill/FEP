package com.futuredyme.ServiceLayers.Dto.Generic.Primary;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Physical.Asset.AssetClosure;
import com.futuredyme.Data.Generic.Physical.Asset.AssetType;

import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

/**
 * DTO for {@link Asset}
 */
@GenerateZodSchema
public record AssetDto(Long id, String name, Long assetTypeId, String assetTypeName, boolean assetTypeIsMoveable,
                       Long ownerId, Integer distanceFromRoot) implements Serializable, DtoWrapper<Asset, AssetDto, Long>, LongIdentifiable {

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
        AssetType assetType = asset.getType();
        List<AssetClosure> closuresAsChild = asset.getClosuresAsChild();
        AssetClosure assetClosure = closuresAsChild.get(closuresAsChild.size() - 1);
        Integer distanceFromRoot = assetClosure.getDepth();

        return new AssetDto(
                asset.getId(),
                asset.getName(),
                assetType.getId(),
                assetType.getName(),
                assetType.getMoveable(),
                Optional.ofNullable(asset.getOwner()).map(Party::getId).orElse(null),
                distanceFromRoot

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