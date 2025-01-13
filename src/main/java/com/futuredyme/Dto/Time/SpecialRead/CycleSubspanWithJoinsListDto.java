package com.futuredyme.Dto.Time.SpecialRead;

import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanJoinProcessor;
import jakarta.validation.constraints.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * DTO for {@link CycleSubspan} that aggregates the {@link com.futuredyme.Entities.Time.CycleSubspanGroup that it is a member of}.
 * Separates the CSGs that it starts, from those it is a tail part.
 */
public record CycleSubspanWithJoinsListDto(
        Long id,
        @Nullable TimeSpanDto timeSpan,
        Long parentCycleId,
        String name,
        Map<Integer, CsjNestedDto> cycleSubspanJoins,
        @NotNull Integer zeroIndexedCycleDay,
        @NotNull Integer dayOrdinal,
        Map<Integer, List<CsjNestedDto>> joinsIfNotFirst) implements Serializable, Identifiable<Long> {

  public static List<CycleSubspanWithJoinsListDto> extract(CycleSubspanJoinProcessor cycleSubspanJoinProcessor) {
    Collection<CycleSubspan> cycleSubspanSet = cycleSubspanJoinProcessor.getCycleSubspanSet();
    return cycleSubspanSet.stream()
            .map(cs -> {
              Map<Integer, List<CycleSubspanJoin>> nonOrdinalOneMap = cycleSubspanJoinProcessor.getNonOrdinalOneMap(cs);
              Map<Integer, CycleSubspanJoin> ordinalOneMap = cycleSubspanJoinProcessor.getOrdinalOneMap(cs);
              Function<CycleSubspanJoin, CsjNestedDto> csjNestedDtoFunction = v -> new CsjNestedDto(v.getId(), cs.getId(), cycleSubspanJoinProcessor.getCycleSubspanGroupSize(v), v.getCycleSubspanGroup().getId(), v.getJoinOrdinal());
              Map<Integer, CsjNestedDto> ordinalOneJoins = MappingFunctions.replaceValuesKeepKeys(ordinalOneMap, csjNestedDtoFunction);
              Map<Integer, List<CsjNestedDto>> nonOrdinalOneJoins = MappingFunctions.replaceValuesKeepKeys(nonOrdinalOneMap, v -> v.stream().map(csjNestedDtoFunction).toList());
              return new CycleSubspanWithJoinsListDto(
                      cs.getId(),
                      cs.getTimeSpan().convertToDto(),
                      cs.getCycle().getId(),
                      cs.getName(),
                      ordinalOneJoins,
                      cs.getZeroIndexedCycleDay(),
                      cs.getDayOrdinal(),
                      nonOrdinalOneJoins
              );
            })
            .toList();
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
