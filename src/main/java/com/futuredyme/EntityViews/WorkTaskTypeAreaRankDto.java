package com.futuredyme.EntityViews;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Utils.Maths;

import java.io.Serializable;

/**
 * DTO for {@link WorkTaskTypeAreaRank}
 */
public record WorkTaskTypeAreaRankDto(
        Long id,
        Double taskArea,
        Integer workTaskTypeRank,
        Long assetRolesRequiredPerTask,
        Long providerRolesRequiredPerTask,
        Integer assetClassificationRank,
        Integer providerClassificationRank
) implements Serializable, LongIdentifiable, DtoWrapper<WorkTaskTypeAreaRank, WorkTaskTypeAreaRankDto, Long> {

    public int getIndex() {
        return Maths.correctToZeroIndexing(workTaskTypeRank());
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

    @Override
    public WorkTaskTypeAreaRankDto unWrapDto() {
        return this;
    }
}