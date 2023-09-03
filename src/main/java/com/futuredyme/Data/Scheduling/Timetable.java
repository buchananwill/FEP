package com.futuredyme.Data.Scheduling;

import java.time.Duration;
import java.util.*;
import java.util.stream.Stream;

public class Timetable implements ITimetable {

    public static final int SECONDS_IN_A_DAY = 86400;
    private final List<TimetablePeriod> periods;
    private final int cycleLengthInWeeks;

    public Set<Integer> getValidLessonTimeSizes() {
        return new HashSet<>(validLessonTimeSizes);
    }

    private final Set<Integer> validLessonTimeSizes = new HashSet<>();

    public Timetable(int cycleLengthInWeeks) {
        this.periods = new ArrayList<>();
        this.cycleLengthInWeeks = cycleLengthInWeeks;
    }

    public void addPeriod(TimetablePeriod period) {
        periods.add(period);
        periods.sort(Comparator.naturalOrder());
    }

    public void addValidLessonTimeSize(int validLessonTimeSize) {
        validLessonTimeSizes.add(validLessonTimeSize);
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
