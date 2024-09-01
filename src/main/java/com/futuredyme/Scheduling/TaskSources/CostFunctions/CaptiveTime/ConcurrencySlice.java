package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;

import java.util.List;

public interface ConcurrencySlice extends CycleSlice{
    List<CycleSlice> getCycleSlices();
    int getConcurrencyCount();
}
