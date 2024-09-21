package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Dto.Interfaces.TriIntersectionDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import jakarta.annotation.Nullable;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link AssetRoleTypeWorkTaskTypeSuitability}
 */
@GenerateZodSchema
public class AssetRoleTypeWorkTaskTypeSuitabilityDto implements
        Serializable,
        LongIdentifiable,
        DtoWrapper<AssetRoleTypeWorkTaskTypeSuitability, AssetRoleTypeWorkTaskTypeSuitabilityDto, Long>,
        TriIntersectionDto<Long, Long, Long>
{
    private final Long id;
    private final Float rating;
    private final String assetRoleTypeName;
    private final Long assetRoleTypeId;
    private final String workTaskTypeName;
    private final Long workTaskTypeId;
    private final Long assetId;
    private final String assetName;
    @Nullable
    private final Boolean isDynamic;

    public AssetRoleTypeWorkTaskTypeSuitabilityDto(Long id, Float rating, String assetRoleTypeName, Long assetRoleTypeId, String workTaskTypeName, Long workTaskTypeId, Long assetId, String assetName, Boolean isDynamic) {
        this.id = id;
        this.rating = rating;
        this.assetRoleTypeName = assetRoleTypeName;
        this.assetRoleTypeId = assetRoleTypeId;
        this.workTaskTypeName = workTaskTypeName;
        this.workTaskTypeId = workTaskTypeId;
        this.assetId = assetId;
        this.assetName = assetName;
        this.isDynamic = isDynamic;
    }

    public Long getId() {
        return id;
    }

    public Float getRating() {
        return rating;
    }

    public String getAssetRoleTypeName() {
        return assetRoleTypeName;
    }

    public Long getAssetRoleTypeId() {
        return assetRoleTypeId;
    }

    public String getWorkTaskTypeName() {
        return workTaskTypeName;
    }

    public Long getWorkTaskTypeId() {
        return workTaskTypeId;
    }

    public Long getAssetId() {
        return assetId;
    }

    public String getAssetName() {
        return assetName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AssetRoleTypeWorkTaskTypeSuitabilityDto entity = (AssetRoleTypeWorkTaskTypeSuitabilityDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.rating, entity.rating) &&
                Objects.equals(this.assetRoleTypeName, entity.assetRoleTypeName) &&
                Objects.equals(this.assetRoleTypeId, entity.assetRoleTypeId) &&
                Objects.equals(this.workTaskTypeName, entity.workTaskTypeName) &&
                Objects.equals(this.workTaskTypeId, entity.workTaskTypeId) &&
                Objects.equals(this.assetId, entity.assetId) &&
                Objects.equals(this.assetName, entity.assetName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, rating, assetRoleTypeName, assetRoleTypeId, workTaskTypeName, workTaskTypeId, assetId, assetName);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "suitabilityRating = " + rating + ", " +
                "assetRoleTypeName = " + assetRoleTypeName + ", " +
                "assetRoleTypeId = " + assetRoleTypeId + ", " +
                "workTaskTypeName = " + workTaskTypeName + ", " +
                "workTaskTypeId = " + workTaskTypeId + ", " +
                "assetId = " + assetId + ", " +
                "assetName = " + assetName + ")";
    }

    public static AssetRoleTypeWorkTaskTypeSuitabilityDto extract(AssetRoleTypeWorkTaskTypeSuitability assetRoleTypeWorkTaskTypeSuitability) {
        return new AssetRoleTypeWorkTaskTypeSuitabilityDto(
                assetRoleTypeWorkTaskTypeSuitability.getId(),
                assetRoleTypeWorkTaskTypeSuitability.getRating(),
                assetRoleTypeWorkTaskTypeSuitability.getAssetRoleType().getName(),
                assetRoleTypeWorkTaskTypeSuitability.getAssetRoleType().getId(),
                assetRoleTypeWorkTaskTypeSuitability.getWorkTaskType().getName(),
                assetRoleTypeWorkTaskTypeSuitability.getWorkTaskType().getId(),
                assetRoleTypeWorkTaskTypeSuitability.getAsset().getId(),
                assetRoleTypeWorkTaskTypeSuitability.getAsset().getName(),
                false);
    }

    @Override
    public AssetRoleTypeWorkTaskTypeSuitabilityDto unWrapDto() {
        return this;
    }

    @Override
    public Long getIdEntityA() {
        return getAssetId();
    }

    @Override
    public Long getIdEntityB() {
        return getWorkTaskTypeId();
    }

    @Override
    public Long getIdEntityC() {
        return getAssetRoleTypeId();
    }

    @Nullable
    public Boolean getDynamic() {
        return isDynamic;
    }
}