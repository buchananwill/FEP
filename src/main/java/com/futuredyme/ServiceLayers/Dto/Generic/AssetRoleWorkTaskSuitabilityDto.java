package com.futuredyme.ServiceLayers.Dto.Generic;

import com.futuredyme.Data.Generic.Interfaces.IntersectionDto;
import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.TriIntersectionDto;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link AssetRoleTypeWorkTaskTypeSuitability}
 */
@GenerateZodSchema
public class AssetRoleWorkTaskSuitabilityDto implements
        Serializable,
        LongIdentifiable,
        DtoWrapper<AssetRoleTypeWorkTaskTypeSuitability, AssetRoleWorkTaskSuitabilityDto, Long>,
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

    public AssetRoleWorkTaskSuitabilityDto(Long id, Float rating, String assetRoleTypeName, Long assetRoleTypeId, String workTaskTypeName, Long workTaskTypeId, Long assetId, String assetName) {
        this.id = id;
        this.rating = rating;
        this.assetRoleTypeName = assetRoleTypeName;
        this.assetRoleTypeId = assetRoleTypeId;
        this.workTaskTypeName = workTaskTypeName;
        this.workTaskTypeId = workTaskTypeId;
        this.assetId = assetId;
        this.assetName = assetName;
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
        AssetRoleWorkTaskSuitabilityDto entity = (AssetRoleWorkTaskSuitabilityDto) o;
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

    public static AssetRoleWorkTaskSuitabilityDto extract(AssetRoleTypeWorkTaskTypeSuitability assetRoleTypeWorkTaskTypeSuitability) {
        return new AssetRoleWorkTaskSuitabilityDto(
                assetRoleTypeWorkTaskTypeSuitability.getId(),
                assetRoleTypeWorkTaskTypeSuitability.getRating(),
                assetRoleTypeWorkTaskTypeSuitability.getAssetRoleType().getName(),
                assetRoleTypeWorkTaskTypeSuitability.getAssetRoleType().getId(),
                assetRoleTypeWorkTaskTypeSuitability.getWorkTaskType().getName(),
                assetRoleTypeWorkTaskTypeSuitability.getWorkTaskType().getId(),
                assetRoleTypeWorkTaskTypeSuitability.getAsset().getId(),
                assetRoleTypeWorkTaskTypeSuitability.getAsset().getName()
        );
    }

    @Override
    public AssetRoleWorkTaskSuitabilityDto unWrapDto() {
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
}