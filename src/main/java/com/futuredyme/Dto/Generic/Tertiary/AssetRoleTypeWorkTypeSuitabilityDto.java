package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Dto.Interfaces.TriIntersectionDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTypeSuitability;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import jakarta.annotation.Nullable;


import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link AssetRoleTypeWorkTypeSuitability}
 */

public class AssetRoleTypeWorkTypeSuitabilityDto implements
        Serializable,
        LongIdentifiable,
        DtoWrapper<AssetRoleTypeWorkTypeSuitability, AssetRoleTypeWorkTypeSuitabilityDto, Long>,
        TriIntersectionDto<Long, Long, Long>
{
    private final Long id;
    private final Float rating;
    private final String assetRoleTypeName;
    private final Long assetRoleTypeId;
    private final String workTypeCategory;
    private final Long workTypeId;
    private final Long assetId;
    private final String assetName;
    @Nullable
    private final Boolean isDynamic;

    public AssetRoleTypeWorkTypeSuitabilityDto(Long id, Float rating, String assetRoleTypeName, Long assetRoleTypeId, String workTypeCategory, Long workTypeId, Long assetId, String assetName, Boolean isDynamic) {
        this.id = id;
        this.rating = rating;
        this.assetRoleTypeName = assetRoleTypeName;
        this.assetRoleTypeId = assetRoleTypeId;
        this.workTypeCategory = workTypeCategory;
        this.workTypeId = workTypeId;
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

    public String getWorkTypeCategory() {
        return workTypeCategory;
    }

    public Long getWorkTypeId() {
        return workTypeId;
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
        AssetRoleTypeWorkTypeSuitabilityDto entity = (AssetRoleTypeWorkTypeSuitabilityDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.rating, entity.rating) &&
                Objects.equals(this.assetRoleTypeName, entity.assetRoleTypeName) &&
                Objects.equals(this.assetRoleTypeId, entity.assetRoleTypeId) &&
                Objects.equals(this.workTypeCategory, entity.workTypeCategory) &&
                Objects.equals(this.workTypeId, entity.workTypeId) &&
                Objects.equals(this.assetId, entity.assetId) &&
                Objects.equals(this.assetName, entity.assetName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, rating, assetRoleTypeName, assetRoleTypeId, workTypeCategory, workTypeId, assetId, assetName);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "suitabilityRating = " + rating + ", " +
                "assetRoleTypeName = " + assetRoleTypeName + ", " +
                "assetRoleTypeId = " + assetRoleTypeId + ", " +
                "workTypeCategory = " + workTypeCategory + ", " +
                "workTypeId = " + workTypeId + ", " +
                "assetId = " + assetId + ", " +
                "assetName = " + assetName + ")";
    }

    public static AssetRoleTypeWorkTypeSuitabilityDto extract(AssetRoleTypeWorkTypeSuitability assetRoleTypeWorkTypeSuitability) {
        return new AssetRoleTypeWorkTypeSuitabilityDto(
                assetRoleTypeWorkTypeSuitability.getId(),
                assetRoleTypeWorkTypeSuitability.getRating(),
                assetRoleTypeWorkTypeSuitability.getAssetRoleType().getName(),
                assetRoleTypeWorkTypeSuitability.getAssetRoleType().getId(),
                assetRoleTypeWorkTypeSuitability.getWorkType().getWorkTypeCategoryName(),
                assetRoleTypeWorkTypeSuitability.getWorkType().getId(),
                assetRoleTypeWorkTypeSuitability.getAsset().getId(),
                assetRoleTypeWorkTypeSuitability.getAsset().getName(),
                false);
    }

    @Override
    public Long getIdEntityA() {
        return getAssetId();
    }

    @Override
    public Long getIdEntityB() {
        return getWorkTypeId();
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