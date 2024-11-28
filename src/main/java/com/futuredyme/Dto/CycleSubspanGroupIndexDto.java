package com.futuredyme.Dto;

import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.Utils.Maths;

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashSet;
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
        return Maths.parseToNumberCollection(cycleSubspanIndexList, str -> Maths.correctToZeroIndexing(Integer.parseInt(str)), new HashSet<>());
    }

    public Set<Long> getCycleSubspanGroupSubsetIdList() {

        return Maths.parseToNumberCollection(subsetIdList, Long::parseLong, new HashSet<>());
    }

    public int getZeroIndexed() {
        return Maths.correctToZeroIndexing(cycleSubspanGroupIndex);
    }
}