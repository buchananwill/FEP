package com.futuredyme.Data.Scheduling.Models;

import com.futuredyme.Data.Scheduling.Functions.CycleModel;
import jakarta.persistence.*;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.*;
import java.util.stream.Stream;

@Entity
public class Cycle implements CycleModel {

    private static Comparator<CombinedCycleTimeSpan> treeOrderComparator = Comparator
            .comparing(CombinedCycleTimeSpan::getSize)
            .thenComparing(CombinedCycleTimeSpan::compareTo);
    @Id
    @GeneratedValue
    private long cycle_id;
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, mappedBy = "parentCycle")
    private Set<CycleTimeSpan> cycleTimeSpans = new TreeSet<>();
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, mappedBy = "parentCycle")
    private Set<CombinedCycleTimeSpan> validCombinedCycleTimeSpans = new TreeSet<>(treeOrderComparator);
    private int cycleLengthInDays;
    private DayOfWeek cycleDayZero;
    @Transient
    private Set<Integer> validCombinedCycleTimeSpanSizes = new HashSet<>();

    public Cycle(int cycleLengthInDays) {
        setCycleLengthInDays(cycleLengthInDays);
    }

    public Cycle() {
    }

    public void addCycleTimeSpan(CycleTimeSpan period) {
        period.setParentCycle(this);
        cycleTimeSpans.add(period);
    }

    public void addValidLessonTimeSize(int validLessonTimeSize) {
        validCombinedCycleTimeSpanSizes.add(validLessonTimeSize);
    }

    @Override
    public List<CycleTimeSpan> getCycleTimeSpans() {
        return (new ArrayList<>(cycleTimeSpans));
    }

    public void setCycleTimeSpans(Set<CycleTimeSpan> cycleTimeSpans) {
        this.cycleTimeSpans = new TreeSet<>();
        cycleTimeSpans.forEach(cycleTimeSpan -> cycleTimeSpan.setParentCycle(this));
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

    public Set<Integer> getValidCombinedCycleTimeSpanSizes() {
        return new HashSet<>(validCombinedCycleTimeSpanSizes);
    }

    @Override
    public Set<CombinedCycleTimeSpan> getValidCombinedCycleTimeSpans() {
        return Set.copyOf(validCombinedCycleTimeSpans);
    }

    public void setValidCombinedCycleTimeSpans(Set<CombinedCycleTimeSpan> validCombinedCycleTimeSpans) {
        this.validCombinedCycleTimeSpans = new TreeSet<>(treeOrderComparator);
        this.validCombinedCycleTimeSpans.addAll(validCombinedCycleTimeSpans);
        validCombinedCycleTimeSpans.forEach(combinedCycleTimeSpan -> combinedCycleTimeSpan.setParentCycle(this));
    }

    public long getCycle_id() {
        return cycle_id;
    }

    public void setCycle_id(long id) {
        this.cycle_id = id;
    }

    public DayOfWeek getCycleDayZero() {
        return cycleDayZero;
    }

    public void setCycleStartDay(DayOfWeek cycleDayZero) {
        this.cycleDayZero = cycleDayZero;
    }


}
