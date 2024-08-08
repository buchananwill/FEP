package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.validation.constraints.NotNull;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * DTO for {@link CycleSubspan}
 */
@GenerateZodSchema
public record CycleSubspanWithJoinsListDto(
        Long id,
        @Nullable TimeSpanDto timeSpan,
        Long parentCycleId,
        String name,
        Map<Integer, CycleSubspanJoinNestedDto> cycleSubspanJoins,
        @NotNull Integer zeroIndexedCycleDay,
        @NotNull Integer dayOrdinal
) implements Serializable, Identifiable<Long> {

  // Common method to avoid code duplication
  private static CycleSubspanWithJoinsListDto createDto(CycleSubspan cycleSubspan, @Nullable TimeSpanDto timeSpanDto) {
    return new CycleSubspanWithJoinsListDto(
            cycleSubspan.getId(),
            timeSpanDto,
            cycleSubspan.getParentCycle().getId(),
            cycleSubspan.getName(),
            cycleSubspan.getCycleSubspanJoins().stream().map(CycleSubspanJoinNestedDto::extract).collect(Collectors.toMap(
                    CycleSubspanJoinNestedDto::cycleSubspanGroupSize,
                    Function.identity()
            )),
            cycleSubspan.getZeroIndexedCycleDay(),
            cycleSubspan.getDayOrdinal()
    );
  }

  public static CycleSubspanWithJoinsListDto extract(CycleSubspan cycleSubspan) {
    TimeSpanDto timeSpanDto = cycleSubspan.getTimeSpan().convertToDto();
    return createDto(cycleSubspan, timeSpanDto);
  }

  public static CycleSubspanWithJoinsListDto extractWithMinimalTimeSpan(CycleSubspan cycleSubspan) {
    TimeSpanDto timeSpanDto = new TimeSpanDto(cycleSubspan.getTimeSpan().getId());
    return createDto(cycleSubspan, timeSpanDto);
  }

  @Override
  public Long getId() {
    return id();
  }
}
