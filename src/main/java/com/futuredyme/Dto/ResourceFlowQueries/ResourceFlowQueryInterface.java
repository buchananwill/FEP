package com.futuredyme.Dto.ResourceFlowQueries;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Collection;

public interface ResourceFlowQueryInterface {


    int getLoad(int index);

    @JsonIgnore
    Collection<Integer> getNonZeroWorkTaskTypeIndexCollection();
}
