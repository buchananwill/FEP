package com.futuredyme.EntityViews.Asset;

import java.io.Serializable;
import java.util.Collection;
import java.util.Objects;

/**
 * DTO for {@link WorkTaskTypeToAssetClassificationSet}
 */
public class WorkTaskTypeToAssetClassificationSetDto implements Serializable {
    private final Long id;
    private final Collection<WorkTaskTypeToAssetClassificationDto> workTaskTypeToAssetClassifications;
    private final Collection<AssetToWorkTaskTypeToAssetClassificationSetDto> assetToWorkTaskTypeToAssetClassificationSet;

    public WorkTaskTypeToAssetClassificationSetDto(Long id, Collection<WorkTaskTypeToAssetClassificationDto> workTaskTypeToAssetClassifications, Collection<AssetToWorkTaskTypeToAssetClassificationSetDto> assetToWorkTaskTypeToAssetClassificationSet) {
        this.id = id;
        this.workTaskTypeToAssetClassifications = workTaskTypeToAssetClassifications;
        this.assetToWorkTaskTypeToAssetClassificationSet = assetToWorkTaskTypeToAssetClassificationSet;
    }

    public Long getId() {
        return id;
    }

    public Collection<WorkTaskTypeToAssetClassificationDto> getWorkTaskTypeToAssetClassifications() {
        return workTaskTypeToAssetClassifications;
    }

    public Collection<AssetToWorkTaskTypeToAssetClassificationSetDto> getAssetToWorkTaskTypeToAssetClassificationSet() {
        return assetToWorkTaskTypeToAssetClassificationSet;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkTaskTypeToAssetClassificationSetDto entity = (WorkTaskTypeToAssetClassificationSetDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.workTaskTypeToAssetClassifications, entity.workTaskTypeToAssetClassifications) &&
                Objects.equals(this.assetToWorkTaskTypeToAssetClassificationSet, entity.assetToWorkTaskTypeToAssetClassificationSet);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, workTaskTypeToAssetClassifications, assetToWorkTaskTypeToAssetClassificationSet);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "workTaskTypeToAssetClassifications = " + workTaskTypeToAssetClassifications + ", " +
                "assetToWorkTaskTypeToAssetClassificationSet = " + assetToWorkTaskTypeToAssetClassificationSet + ")";
    }
}