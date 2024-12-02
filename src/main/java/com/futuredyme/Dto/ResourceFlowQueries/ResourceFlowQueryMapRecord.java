package com.futuredyme.Dto.ResourceFlowQueries;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Collection;
import java.util.Map;
import java.util.stream.IntStream;

public record ResourceFlowQueryMapRecord(Map<Integer, Integer> workTaskTypeIndexToLoadMap) implements ResourceFlowQueryInterface {

    @Override
    public int getLoad(int index) {
        return workTaskTypeIndexToLoadMap.getOrDefault(index, 0);
    }

    /***
     * Returns the "logical Size", i.e. the max index/key value + 1
     */
    @Override
    public int getSize() {
        return getNonZeroWorkTaskTypeIndexCollection().max().orElse(0)+1;
    }

    @Override
    @JsonIgnore
    public IntStream getNonZeroWorkTaskTypeIndexCollection() {
        return workTaskTypeIndexToLoadMap.keySet().stream().mapToInt(Integer::intValue);
    }
}
