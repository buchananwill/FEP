package com.futuredyme.Data.Interface;

import com.futuredyme.Data.Scheduling.TimetablePeriod;

import java.util.List;
import java.util.stream.Stream;

public interface ITimetable {
    public List<TimetablePeriod> getPeriods();
    public Stream<TimetablePeriod> stream();
    public int getCycleLengthInWeeks();

    int getCycleLengthInDays();

    long getCycleLengthInSeconds();

}
