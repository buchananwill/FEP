package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspan;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public interface CycleModel {
    List<CycleSubspan> getCycleSubSpans();
    Stream<CycleSubspan> stream();
    int getCycleLengthInWeeks();

    Integer getCycleLengthInDays();

    long getCycleLengthInSeconds();

    Set<Integer> getValidCycleSubspanGroupSizes();

    List<CycleSubspanGroup> getValidCycleSubspanGroups();

    DayOfWeek getCycleStartDay();

    Long getId();
}
