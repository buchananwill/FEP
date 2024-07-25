package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.validation.constraints.NotNull;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link CycleSubspan}
 */
@GenerateZodSchema
public record CycleSubspanWithJoinsListDto(
        Long id,
        @NotNull TimeSpanDto timeSpan,
        Long parentCycleId,
        String name,
        List<CycleSubspanJoinNestedDto> cycleSubspanJoins,
        @NotNull Integer zeroIndexedCycleDay,
        Integer dayOrdinal
) implements Serializable, Identifiable<Long> {
  public static CycleSubspanWithJoinsListDto extract(CycleSubspan cycleSubspan) {
    return new CycleSubspanWithJoinsListDto(
            cycleSubspan.getId(),
            cycleSubspan.getTimeSpan().convertToDto(),
            cycleSubspan.getParentCycle().getId(),
            cycleSubspan.getName(),
            cycleSubspan.getCycleSubspanJoins().stream().map(CycleSubspanJoinNestedDto::extract).toList(),
            cycleSubspan.getZeroIndexedCycleDay(),
            cycleSubspan.getDayOrdinal()
    );
  }

  @Override
  public Long getId() {
    return id();
  }
}