package com.futuredyme.Data.Scheduling;

import java.time.Duration;
import java.util.*;
import java.util.stream.Stream;

public class Timetable implements ITimetable {

    private final List<CycleDivision> periods;
    private final int cycleLengthInWeeks;

    public Set<Integer> getValidLessonTimeSizes() {
        return new HashSet<>(validLessonTimeSizes);
    }

    private final Set<Integer> validLessonTimeSizes = new HashSet<>();

    public Timetable(int cycleLengthInWeeks) {
        this.periods = new ArrayList<>();
        this.cycleLengthInWeeks = cycleLengthInWeeks;
    }

    public void addPeriod(CycleDivision period) {
        periods.add(period);
        periods.sort(Comparator.naturalOrder());
    }

    public void addValidLessonTimeSize(int validLessonTimeSize) {
        validLessonTimeSizes.add(validLessonTimeSize);
    }



    @Override
    public List<CycleDivision> getPeriods() {
        return (new ArrayList<>(periods));
    }

    @Override
    public Stream<CycleDivision> stream() {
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
