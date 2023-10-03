package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.Scheduling.Models.CycleTimeSpan;
import jakarta.persistence.*;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.*;
import java.util.stream.Stream;

@Entity
public class Cycle implements ITimetable {

    @Id
    @GeneratedValue
    private long id;
    @OneToMany
    private Set<CycleTimeSpan> cycleTimeSpans = new TreeSet<>();
    private int cycleLengthInWeeks;
    private int cycleLengthInDays;

    @Transient
    private Set<Integer> validLessonTimeSizes = new HashSet<>();

    public Cycle(int cycleLengthInDays) {
        this.cycleLengthInWeeks = cycleLengthInDays / DayOfWeek.values().length;
        this.cycleLengthInDays = cycleLengthInDays;
    }

    public Cycle() {
    }

    public void addPeriod(CycleTimeSpan period) {
        cycleTimeSpans.add(period);
    }

    public void addValidLessonTimeSize(int validLessonTimeSize) {
        validLessonTimeSizes.add(validLessonTimeSize);
    }

    @Override
    public List<CycleTimeSpan> getCycleTimeSpans() {
        return (new ArrayList<>(cycleTimeSpans));
    }

    public void setCycleTimeSpans(Set<CycleTimeSpan> cycleTimeSpans) {
        this.cycleTimeSpans = new TreeSet<>(cycleTimeSpans);
    }

    @Override
    public Stream<CycleTimeSpan> stream() {
        return cycleTimeSpans.stream();
    }

    @Override
    public int getCycleLengthInWeeks() {
        return cycleLengthInDays / DayOfWeek.values().length;
    }

    @Override
    public int getCycleLengthInDays() {
        return cycleLengthInDays;
    }

    public void setCycleLengthInDays(int cycleLengthInDays) {
        this.cycleLengthInDays = cycleLengthInDays;
    }

    @Override
    public long getCycleLengthInSeconds() {
        return Duration.ofDays(getCycleLengthInDays()).toSeconds();
    }

    public Set<Integer> getValidLessonTimeSizes() {
        return new HashSet<>(validLessonTimeSizes);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}
