package com.futuredyme.Data.Generic.Scheduling.Models;

import com.futuredyme.Data.Generic.Scheduling.Functions.CycleModel;
import jakarta.persistence.*;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.*;
import java.util.stream.Stream;

@Entity
public class Cycle implements CycleModel {

    private static Comparator<CombinedCycleSubSpan> treeOrderComparator = Comparator
            .comparing(CombinedCycleSubSpan::getSize)
            .thenComparing(CombinedCycleSubSpan::compareTo);
    @Id
    @GeneratedValue
    private long cycle_id;
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, mappedBy = "parentCycle")
    private Set<CycleSubSpan> cycleSubSpans = new TreeSet<>();
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, mappedBy = "parentCycle")
    private Set<CombinedCycleSubSpan> validCombinedCycleSubSpans = new TreeSet<>(treeOrderComparator);
    private int cycleLengthInDays;
    private DayOfWeek cycleDayZero;
    @Transient
    private Set<Integer> validCombinedCycleSubSpanSizes = new HashSet<>();

    public Cycle(int cycleLengthInDays) {
        setCycleLengthInDays(cycleLengthInDays);
    }

    public Cycle() {
    }

    public void addCycleTimeSpan(CycleSubSpan period) {
        period.setParentCycle(this);
        cycleSubSpans.add(period);
    }

    public void addValidLessonTimeSize(int validLessonTimeSize) {
        validCombinedCycleSubSpanSizes.add(validLessonTimeSize);
    }

    @Override
    public List<CycleSubSpan> getCycleSubSpans() {
        return (new ArrayList<>(cycleSubSpans));
    }

    public void setCycleSubSpans(Set<CycleSubSpan> cycleSubSpans) {
        this.cycleSubSpans = new TreeSet<>(cycleSubSpans);
        cycleSubSpans.forEach(cycleTimeSpan -> cycleTimeSpan.setParentCycle(this));
    }

    @Override
    public Stream<CycleSubSpan> stream() {
        return cycleSubSpans.stream().sorted();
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

    public Set<Integer> getValidCombinedCycleSubSpanSizes() {
        return new HashSet<>(validCombinedCycleSubSpanSizes);
    }

    @Override
    public Set<CombinedCycleSubSpan> getValidCombinedCycleTimeSpans() {
        return Set.copyOf(validCombinedCycleSubSpans);
    }

    public void setValidCombinedCycleTimeSpans(Set<CombinedCycleSubSpan> validCombinedCycleSubSpans) {
        this.validCombinedCycleSubSpans = new TreeSet<>(treeOrderComparator);
        this.validCombinedCycleSubSpans.addAll(validCombinedCycleSubSpans);
        validCombinedCycleSubSpans.forEach(combinedCycleTimeSpan -> combinedCycleTimeSpan.setParentCycle(this));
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
