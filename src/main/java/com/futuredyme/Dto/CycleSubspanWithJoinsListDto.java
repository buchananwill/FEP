package com.futuredyme.Dto;

import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.EntityViews.time.CycleSubspanView;
import jakarta.validation.constraints.NotNull;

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
    Map<Integer, CycleSubspanJoinNestedDto> joinsWhereFirst = getJoinsWhereFirst(trueIfFirst);
    Map<Integer, List<CycleSubspanJoinNestedDto>> otherJoins = getOtherJoins(trueIfFirst);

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

  private static @org.jetbrains.annotations.NotNull Map<Integer, List<CycleSubspanJoinNestedDto>> getOtherJoins(Map<Boolean, List<CycleSubspanJoinNestedDto>> trueIfFirst) {
    return trueIfFirst.get(false).stream().collect(Collectors.groupingBy(CycleSubspanJoinNestedDto::cycleSubspanGroupSize));
  }

  private static @org.jetbrains.annotations.NotNull Map<Integer, CycleSubspanJoinNestedDto> getJoinsWhereFirst(Map<Boolean, List<CycleSubspanJoinNestedDto>> trueIfFirst) {
    return trueIfFirst.get(true).stream().collect(Collectors.toMap(
            CycleSubspanJoinNestedDto::cycleSubspanGroupSize,
            Function.identity()
    ));
  }

  public static CycleSubspanWithJoinsListDto extract(CycleSubspan cycleSubspan) {
    TimeSpanDto timeSpanDto = cycleSubspan.getTimeSpan().convertToDto();
    return createDto(cycleSubspan, timeSpanDto);
  }

  public static CycleSubspanWithJoinsListDto extractWithMinimalTimeSpan(CycleSubspan cycleSubspan) {
    TimeSpanDto timeSpanDto = new TimeSpanDto(cycleSubspan.getTimeSpan().getId());
    return createDto(cycleSubspan, timeSpanDto);
  }
// TODO fix this once the CycleSubspanGroupView is working again.
//  public static CycleSubspanWithJoinsListDto extract(CycleSubspanView cycleSubspanView, List<CycleSubspanGroupViewDto.CycleSubspanJoinViewLeanDto> listOfJoins, Map<Long, CycleSubspanGroupViewDto> longCycleSubspanGroupViewDtoMap) {
//    Map<Boolean, List<CycleSubspanJoinNestedDto>> trueIfFirst = listOfJoins.stream().map(joinLean -> {
//      CycleSubspanGroupViewDto cycleSubspanGroupViewDto = longCycleSubspanGroupViewDtoMap.get(joinLean.cycleSubspanGroupId());
//      return new CycleSubspanJoinNestedDto(
//              joinLean.id(),
//              cycleSubspanView.getId(),
//              cycleSubspanGroupViewDto.cycleSubspanJoinViewLeanDtos().size(),
//              cycleSubspanGroupViewDto.id(),
//              joinLean.joinOrdinal()
//      );
//    }).collect(Collectors.partitioningBy(joinDto -> joinDto.joinOrdinal().equals(1)));
//    Map<Integer, CycleSubspanJoinNestedDto> joinsWhereFirst = getJoinsWhereFirst(trueIfFirst);
//    Map<Integer, List<CycleSubspanJoinNestedDto>> otherJoins = getOtherJoins(trueIfFirst);
//    return new CycleSubspanWithJoinsListDto(
//            cycleSubspanView.getId(),
//            new TimeSpanDto(
//                    -1L,
//                    null,
//                    cycleSubspanView.getStartTime(),
//                    null,
//                    cycleSubspanView.getEndTime(),
//                    null
//            ),
//            cycleSubspanView.getCycleId(),
//            cycleSubspanView.getName(),
//            joinsWhereFirst,
//            cycleSubspanView.getZeroIndexedCycleDay(),
//            cycleSubspanView.getDayOrdinal(),
//            otherJoins
//    );
//
//  }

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
