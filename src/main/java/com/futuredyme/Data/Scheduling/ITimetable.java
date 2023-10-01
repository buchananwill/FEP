package com.futuredyme.Data.Scheduling;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public interface ITimetable {
    public List<CycleDivision> getPeriods();
    public Stream<CycleDivision> stream();
    public int getCycleLengthInWeeks();

    int getCycleLengthInDays();

    long getCycleLengthInSeconds();

    Set<Integer> getValidLessonTimeSizes();
}
