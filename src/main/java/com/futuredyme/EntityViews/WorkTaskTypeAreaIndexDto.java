package com.futuredyme.EntityViews;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.io.Serializable;

/**
 * DTO for {@link WorkTaskTypeAreaIndex}
 */
public record WorkTaskTypeAreaIndexDto(
        Long id,
        Integer workTaskTypeIndex,
        Double taskArea,
        String assetClassificationList,
        String providerClassificationList,
        Long numInnerSets,
        Integer assetClassificationSetId,
        Integer providerClassificationSetId,
        Double totalAreaForAssetClassification,
        Double totalAreaForProviderClassification,
        Double ratioTasksOverAssetRoles,
        Double ratioTasksOverProviderRoles,
        Long assetRolesRequired, Long providerRolesRequired) implements Serializable, LongIdentifiable {

    public int getZeroIndexed() {
        return workTaskTypeIndex() - 1;
    }

    @Override
    public Long getId() {
        return id;
    }
}