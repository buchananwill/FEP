package com.futuredyme.Data.Domain.EducationScheduling.Functions;

import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Time.CycleSubspan;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public interface CycleModel {
    List<CycleSubspan> getCycleSubSpans();
    Stream<CycleSubspan> stream();
    int getCycleLengthInWeeks();

    int getCycleLengthInDays();

    long getCycleLengthInSeconds();

    Set<Integer> getValidCycleSubspanGroupSizes();

    Set<CycleSubspanGroup> getValidCycleSubspanGroups();

    DayOfWeek getCycleStartDay();
}
