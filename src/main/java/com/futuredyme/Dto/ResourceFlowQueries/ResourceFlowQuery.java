package com.futuredyme.Dto.ResourceFlowQueries;

import java.util.Map;

public record ResourceFlowQuery(Map<Long, Integer> workTaskTypeIdToLoadMap) {
}
