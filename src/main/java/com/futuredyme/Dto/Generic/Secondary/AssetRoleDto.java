package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link AssetRole}
 */
@GenerateZodSchema
public class AssetRoleDto implements Serializable, DtoWrapper<AssetRole, AssetRoleDto, Long> {
    private final Long assetId;
    private final String assetAssetCode;
    private final String assetName;
    private final String name;
    private final AssetRoleTypeDto assetRoleType;
    private final Long id;

    public AssetRoleDto(Long id, AssetRoleTypeDto assetRoleType, String name, Long assetId, String assetAssetCode, String assetName) {
        this.assetId = assetId;
        this.assetAssetCode = assetAssetCode;
        this.assetName = assetName;
        this.name = name;
        this.assetRoleType = assetRoleType;
        this.id = id;
    }

    public static AssetRoleDto extract(AssetRole assetRole) {
        return new AssetRoleDto(
                assetRole.getId(),
                assetRole.getAssetRoleType().convertToDto(),
                assetRole.getName(),
                assetRole.getId(),
                assetRole.getAsset().getAssetCode(),
                assetRole.getAsset().getName()
        );
    }

    public Long getAssetId() {
        return assetId;
    }

    public String getAssetAssetCode() {
        return assetAssetCode;
    }

    public String getAssetName() {
        return assetName;
    }

    public String getName() {
        return name;
    }

    public AssetRoleTypeDto getAssetRoleType() {
        return assetRoleType;
    }

    public Long getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AssetRoleDto entity = (AssetRoleDto) o;
        return Objects.equals(this.assetId, entity.assetId) &&
                Objects.equals(this.assetAssetCode, entity.assetAssetCode) &&
                Objects.equals(this.assetName, entity.assetName) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.assetRoleType, entity.assetRoleType) &&
                Objects.equals(this.id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(assetId, assetAssetCode, assetName, name, assetRoleType, id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "assetId = " + assetId + ", " +
                "assetAssetCode = " + assetAssetCode + ", " +
                "assetName = " + assetName + ", " +
                "name = " + name + ", " +
                "assetRoleType = " + assetRoleType + ", " +
                "id = " + id + ")";
    }

    @Override
    public AssetRoleDto unWrapDto() {
        return this;
    }
}