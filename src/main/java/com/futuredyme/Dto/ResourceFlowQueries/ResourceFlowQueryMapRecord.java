package com.futuredyme.Dto.ResourceFlowQueries;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Collection;
import java.util.Map;
import java.util.stream.IntStream;

public record ResourceFlowQueryMapRecord(Map<Integer, Integer> workTypeIndexToLoadMap) implements ResourceFlowQueryInterface {

    @Override
    public int getLoad(int index) {
        return workTypeIndexToLoadMap.getOrDefault(index, 0);
    }

    /***
     * Returns the "logical Size", i.e. the max index/key value + 1
     */
    @Override
    public int getSize() {
        return getNonZeroWorkTypeIndexCollection().max().orElse(0)+1;
    }

    @Override
    @JsonIgnore
    public IntStream getNonZeroWorkTypeIndexCollection() {
        return workTypeIndexToLoadMap.keySet().stream().mapToInt(Integer::intValue);
    }
}
