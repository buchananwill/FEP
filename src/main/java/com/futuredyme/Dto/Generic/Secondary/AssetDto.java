package com.futuredyme.Dto.Generic.Secondary;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Asset.AssetType;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.util.Optional;

/**
 * DTO for {@link Asset}
 */
@GenerateZodSchema
public record AssetDto(
        Long id,
        String name,
        @Nullable Long ownerId,
        AssetTypeDto type
) implements Serializable, DtoWrapper<Asset, AssetDto, Long>, LongIdentifiable, HasName {

    @Override
    public String toString() {
        return "AssetDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", ownerId=" + ownerId +
                ", type=" + type +
                '}';
    }

    public static AssetDto extract(@NotNull Asset asset) {
        AssetType assetType = asset.getType();

        return new AssetDto(
                asset.getId(),
                asset.getName(),
                Optional.ofNullable(asset.getOwner()).map(Party::getId).orElse(null),
                assetType.convertToDto()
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

    @JsonIgnore
    @Override
    public String getName() {
        return name();
    }
}