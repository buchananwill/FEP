package com.futuredyme.Data.Scheduling.Functions;

import com.futuredyme.Data.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Scheduling.Models.CycleSubSpan;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public interface CycleModel {
    List<CycleSubSpan> getCycleTimeSpans();
    Stream<CycleSubSpan> stream();
    int getCycleLengthInWeeks();

    int getCycleLengthInDays();

    long getCycleLengthInSeconds();

    Set<Integer> getValidCombinedCycleTimeSpanSizes();

    Set<CombinedCycleSubSpan> getValidCombinedCycleTimeSpans();
}
