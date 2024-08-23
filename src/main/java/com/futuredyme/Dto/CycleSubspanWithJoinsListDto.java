package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.validation.constraints.NotNull;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
        @NotNull Integer dayOrdinal,
        Map<Integer, List<CycleSubspanJoinNestedDto>> joinsIfNotFirst) implements Serializable, Identifiable<Long> {

  // Common method to avoid code duplication
  private static CycleSubspanWithJoinsListDto createDto(CycleSubspan cycleSubspan, @Nullable TimeSpanDto timeSpanDto) {
    Map<Boolean, List<CycleSubspanJoinNestedDto>> trueIfFirst = cycleSubspan.getCycleSubspanJoins().stream().map(CycleSubspanJoinNestedDto::extract).collect(Collectors.partitioningBy(cycleSubspanJoinNestedDto -> cycleSubspanJoinNestedDto.joinOrdinal().equals(1)));
    Map<Integer, CycleSubspanJoinNestedDto> joinsWhereFirst = trueIfFirst.get(true).stream().collect(Collectors.toMap(
            CycleSubspanJoinNestedDto::cycleSubspanGroupSize,
            Function.identity()
    ));
    Map<Integer, List<CycleSubspanJoinNestedDto>> otherJoins = trueIfFirst.get(false).stream().collect(Collectors.groupingBy(CycleSubspanJoinNestedDto::cycleSubspanGroupSize));

    return new CycleSubspanWithJoinsListDto(
            cycleSubspan.getId(),
            timeSpanDto,
            cycleSubspan.getCycle().getId(),
            cycleSubspan.getName(),
            joinsWhereFirst,
            cycleSubspan.getZeroIndexedCycleDay(),
            cycleSubspan.getDayOrdinal(),
            otherJoins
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

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof CycleSubspanWithJoinsListDto that)) return false;
    return Objects.equals(getId(), that.getId()) && Objects.equals(name, that.name) && Objects.equals(parentCycleId, that.parentCycleId) && Objects.equals(dayOrdinal, that.dayOrdinal) && Objects.equals(timeSpan, that.timeSpan) && Objects.equals(zeroIndexedCycleDay, that.zeroIndexedCycleDay) && Objects.equals(cycleSubspanJoins, that.cycleSubspanJoins) && Objects.equals(joinsIfNotFirst, that.joinsIfNotFirst);
  }

  @Override
  public int hashCode() {
    return Objects.hash(getId(), timeSpan, parentCycleId, name, cycleSubspanJoins, zeroIndexedCycleDay, dayOrdinal, joinsIfNotFirst);
  }
}
