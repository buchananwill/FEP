package com.futuredyme.Dto.Time.SpecialRead;

import com.futuredyme.Entities.Time.CycleSubspanJoin;


import java.io.Serializable;

/**
 * DTO for {@link CycleSubspanJoin}.
 * Aggregates the data about the {@link com.futuredyme.Entities.Time.CycleSubspanGroup} that is joined to the listed {@link com.futuredyme.Entities.Time.CycleSubspan}.
 */
public record CsjNestedDto(
        Long id,
        Long cycleSubspanId,
        Integer cycleSubspanGroupSize,
        Long cycleSubspanGroupId,
        Integer joinOrdinal
) implements Serializable {
  public static CsjNestedDto extract(CycleSubspanJoin cycleSubspanJoin) {
    return new CsjNestedDto(
            cycleSubspanJoin.getId(),
            cycleSubspanJoin.getCycleSubspan().getId(),
            cycleSubspanJoin.getCycleSubspanGroup().getSize(),
            cycleSubspanJoin.getCycleSubspanGroup().getId(),
            cycleSubspanJoin.getJoinOrdinal()
    );
  }
}