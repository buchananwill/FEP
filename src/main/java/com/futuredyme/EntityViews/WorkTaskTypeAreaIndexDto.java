package com.futuredyme.EntityViews;

import java.io.Serializable;

/**
 * DTO for {@link WorkTaskTypeAreaIndex}
 */
public record WorkTaskTypeAreaIndexDto(Long id, Integer workTaskTypeIndex, Double taskArea,
                                       String assetClassificationList, String providerClassificationList,
                                       Long numInnerSets, Integer assetClassificationSetId,
                                       Integer providerClassificationSetId, Double totalAreaForAssetClassification,
                                       Double totalAreaForProviderClassification, Double ratioTasksOverAssetRoles,
                                       Double ratioTasksOverProviderRoles) implements Serializable {

    int getZeroIndexed() {
        return workTaskTypeIndex() - 1;
    }

}