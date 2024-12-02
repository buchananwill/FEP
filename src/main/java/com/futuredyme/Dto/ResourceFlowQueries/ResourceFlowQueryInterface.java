package com.futuredyme.Dto.ResourceFlowQueries;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.Collection;
import java.util.stream.IntStream;

public interface ResourceFlowQueryInterface {


    int getLoad(int index);

    @JsonIgnore
    IntStream getNonZeroWorkTaskTypeIndexCollection();

    int getSize();
}
