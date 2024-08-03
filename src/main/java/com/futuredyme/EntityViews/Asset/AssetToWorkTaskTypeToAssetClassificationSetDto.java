package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetDto;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link AssetToWorkTaskTypeToAssetClassificationSet}
 */
public class AssetToWorkTaskTypeToAssetClassificationSetDto implements Serializable {
    private final AssetDto idId;
    private final Long idClassificationSetId;

    public AssetToWorkTaskTypeToAssetClassificationSetDto(AssetDto idId, Long idClassificationSetId) {
        this.idId = idId;
        this.idClassificationSetId = idClassificationSetId;
    }

    public AssetDto getIdId() {
        return idId;
    }

    public Long getIdClassificationSetId() {
        return idClassificationSetId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AssetToWorkTaskTypeToAssetClassificationSetDto entity = (AssetToWorkTaskTypeToAssetClassificationSetDto) o;
        return Objects.equals(this.idId, entity.idId) &&
                Objects.equals(this.idClassificationSetId, entity.idClassificationSetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idId, idClassificationSetId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "idId = " + idId + ", " +
                "idClassificationSetId = " + idClassificationSetId + ")";
    }
}