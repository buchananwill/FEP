package com.futuredyme.Data.Generic.Scheduling.Functions;

import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public interface CycleModel {
    List<CycleSubSpan> getCycleTimeSpans();
    Stream<CycleSubSpan> stream();
    int getCycleLengthInWeeks();

    int getCycleLengthInDays();

    long getCycleLengthInSeconds();

    Set<Integer> getValidCombinedCycleSubSpanSizes();

    Set<CombinedCycleSubSpan> getValidCombinedCycleTimeSpans();
}
