package com.futuredyme.Dto;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * DTO for {@link com.futuredyme.EntityViews.time.CycleSubspanGroupIndex}
 */
public record CycleSubspanGroupIndexDto(
        Long cycleSubspanGroupId,
        String cycleSubspanIndexList,
        Integer cycleSubspanGroupIndex,
        Long cycleId,
        Integer size,
        Integer zeroIndexedCycleDay, String subsetIdList) implements Serializable {

    public Set<Integer> getCycleSubspanIndexIntSet() {
        return Arrays.stream(cycleSubspanIndexList.split(",")).map(Integer::parseInt).collect(Collectors.toSet());
    }

    public Set<Long> getCycleSubspanGroupSubsetIdList() {
        return Arrays.stream(subsetIdList.split(",")).map(Long::parseLong).collect(Collectors.toSet());
    }
}