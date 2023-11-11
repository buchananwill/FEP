package com.futuredyme.Data.Generic.Scheduling.Functions;

import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public interface CycleModel {
    List<CycleSubspan> getCycleSubSpans();
    Stream<CycleSubspan> stream();
    int getCycleLengthInWeeks();

    int getCycleLengthInDays();

    long getCycleLengthInSeconds();

    Set<Integer> getValidCombinedCycleSubSpanSizes();

    Set<CombinedCycleSubSpan> getValidCombinedCycleTimeSpans();
}
