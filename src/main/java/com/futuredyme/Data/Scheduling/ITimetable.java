package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.Scheduling.Models.CycleTimeSpan;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public interface ITimetable {
    List<CycleTimeSpan> getCycleTimeSpans();
    Stream<CycleTimeSpan> stream();
    int getCycleLengthInWeeks();

    int getCycleLengthInDays();

    long getCycleLengthInSeconds();

    Set<Integer> getValidLessonTimeSizes();
}
