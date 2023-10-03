package com.futuredyme.Data.Scheduling.Functions;

import com.futuredyme.Data.Scheduling.Models.CombinedCycleTimeSpan;
import com.futuredyme.Data.Scheduling.Models.CycleTimeSpan;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public interface CycleModel {
    List<CycleTimeSpan> getCycleTimeSpans();
    Stream<CycleTimeSpan> stream();
    int getCycleLengthInWeeks();

    int getCycleLengthInDays();

    long getCycleLengthInSeconds();

    Set<Integer> getValidCombinedCycleTimeSpanSizes();

    Set<CombinedCycleTimeSpan> getValidCombinedCycleTimeSpans();
}
