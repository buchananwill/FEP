package com.futuredyme.Dto.ResourceFlowQueries;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Map;
import java.util.Set;

public record ResourceFlowQuery(Map<Long, Integer> workTaskTypeIdToLoadMap) {

    @JsonIgnore
    public Set<Long> getWorkTaskTypeIdSet() {
        return workTaskTypeIdToLoadMap.keySet();
    }
}
