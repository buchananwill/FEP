package com.futuredyme.EntityViews;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Utils.Maths;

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
        Long assetRolesRequired,
        Long providerRolesRequired
) implements Serializable, LongIdentifiable, DtoWrapper<WorkTaskTypeAreaIndex, WorkTaskTypeAreaIndexDto, Long> {

    public int getZeroIndexed() {
        return Maths.correctToZeroIndexing(workTaskTypeIndex());
    }

    public int getAssetClassificationZeroIndex() {
        return Maths.correctToZeroIndexing(assetClassificationSetId);
    }

    public int getProviderClassificationZeroIndex() {
        return Maths.correctToZeroIndexing(providerClassificationSetId);
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public WorkTaskTypeAreaIndexDto unWrapDto() {
        return this;
    }
}