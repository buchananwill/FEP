package com.futuredyme.Dto;

import com.futuredyme.Entities.Time.CycleSubspanJoin;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link CycleSubspanJoin}
 */
@GenerateZodSchema
public record CycleSubspanJoinNestedDto(
        Long id,
        Long cycleSubspanId,
        Integer cycleSubspanGroupSize,
        Long cycleSubspanGroupId,
        Integer joinOrdinal
) implements Serializable {
  public static CycleSubspanJoinNestedDto extract(CycleSubspanJoin cycleSubspanJoin) {
    return new CycleSubspanJoinNestedDto(
            cycleSubspanJoin.getId(),
            cycleSubspanJoin.getCycleSubspan().getId(),
            cycleSubspanJoin.getCycleSubspanGroup().getSize(),
            cycleSubspanJoin.getCycleSubspanGroup().getId(),
            cycleSubspanJoin.getJoinOrdinal()
    );
  }
}