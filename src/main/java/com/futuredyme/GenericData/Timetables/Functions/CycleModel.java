package com.futuredyme.GenericData.Timetables.Functions;

import com.futuredyme.GenericData.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;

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
