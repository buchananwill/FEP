package com.futuredyme.Dto.ResourceFlowQueries;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Map;
import java.util.Set;

public record ResourceFlowQuery(Map<Integer, Integer> workTaskTypeIndexToLoadMap) {

    @JsonIgnore
    public Set<Integer> getWorkTaskTypeIndexSet() {
        return workTaskTypeIndexToLoadMap.keySet();
    }
}
