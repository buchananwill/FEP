package com.futuredyme.EntityViews;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Utils.Maths;

import java.io.Serializable;

/**
 * DTO for {@link WorkTypeAreaRank}
 */
public record WorkTypeAreaRankDto(
        Long id,
        Double taskArea,
        Integer workTypeRank,
        Long assetRolesRequiredPerTask,
        Long providerRolesRequiredPerTask,
        Integer assetClassificationRank,
        Integer providerClassificationRank
) implements Serializable, LongIdentifiable, DtoWrapper<WorkTypeAreaRank, WorkTypeAreaRankDto, Long> {

    public int getIndex() {
        return Maths.correctToZeroIndexing(workTypeRank());
    }

    public int getAssetClassificationIndex() {
        return Maths.correctToZeroIndexing(assetClassificationRank);
    }

    public int getProviderClassificationIndex() {
        return Maths.correctToZeroIndexing(providerClassificationRank);
    }

    @Override
    public Long getId() {
        return id;
    }

}