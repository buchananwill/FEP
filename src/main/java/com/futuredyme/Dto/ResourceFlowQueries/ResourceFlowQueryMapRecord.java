package com.futuredyme.Dto.ResourceFlowQueries;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Collection;
import java.util.Map;

public record ResourceFlowQueryMapRecord(Map<Integer, Integer> workTaskTypeIndexToLoadMap) implements ResourceFlowQueryInterface {

    @Override
    public int getLoad(int index) {
        return workTaskTypeIndexToLoadMap.getOrDefault(index, 0);
    }

    @Override
    @JsonIgnore
    public Collection<Integer> getNonZeroWorkTaskTypeIndexCollection() {
        return workTaskTypeIndexToLoadMap.keySet();
    }
}
