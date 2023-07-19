package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.Interface.ITimetable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class Timetable implements ITimetable {

    public static final int SECONDS_IN_A_DAY = 86400;
    private final List<TimetablePeriod> periods;
    private final int cycleLengthInWeeks;

    public Timetable(int cycleLengthInWeeks) {
        this.periods = new ArrayList<>();
        this.cycleLengthInWeeks = cycleLengthInWeeks;
    }

    public void addPeriod(TimetablePeriod period) {
        periods.add(period);
        periods.sort(Comparator.naturalOrder());
    }

    @Override
    public List<TimetablePeriod> getPeriods() {
        return (new ArrayList<>(periods));
    }

    @Override
    public Stream<TimetablePeriod> stream() {
        return periods.stream();
    }

    @Override
    public int getCycleLengthInWeeks() {
        return cycleLengthInWeeks;
    }

    @Override
    public int getCycleLengthInDays() {
        return cycleLengthInWeeks * 7;
    }

    @Override
    public long getCycleLengthInSeconds() {
        return Duration.ofDays(getCycleLengthInDays()).toSeconds();
    }

}
