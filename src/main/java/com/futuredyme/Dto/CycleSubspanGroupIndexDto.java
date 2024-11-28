package com.futuredyme.Dto;

import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.Utils.Maths;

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
        Integer zeroIndexedCycleDay,
        String subsetIdList) implements Serializable {

    public Set<Integer> getCycleSubspanIndexIntSetZeroIndexed() {
        return Arrays.stream(cycleSubspanIndexList.split(",")).map(Integer::parseInt).map(Maths::correctToZeroIndexing).collect(Collectors.toSet());
    }

    public Set<Long> getCycleSubspanGroupSubsetIdList() {
        return Arrays.stream(subsetIdList.split(",")).map(Long::parseLong).collect(Collectors.toSet());
    }

    public int getZeroIndexed() {
        return Maths.correctToZeroIndexing(cycleSubspanGroupIndex);
    }
}