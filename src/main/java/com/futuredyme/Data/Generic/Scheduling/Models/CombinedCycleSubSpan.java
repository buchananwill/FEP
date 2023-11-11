package com.futuredyme.Data.Generic.Scheduling.Models;

import jakarta.persistence.*;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Stream;



@Entity
public class CombinedCycleSubSpan implements Comparable<CombinedCycleSubSpan>{


    public Set<CycleSubspan> getCycleSubSpans() {
        return Set.copyOf(cycleSubspans);
    }

    public void setCycleTimeSpans(Set<CycleSubspan> cycleSubspans) {
        this.cycleSubspans = new TreeSet<>(cycleSubspans);
    }

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "cycle_subspan_combinations",
            joinColumns = @JoinColumn(name = "combined_cycle_subspan_id"),
            inverseJoinColumns = @JoinColumn(name = "cycle_subspan_id")
    )
    private Set<CycleSubspan> cycleSubspans = new HashSet<>();
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Cycle parentCycle;
    private int size;
    @Id
    @GeneratedValue
    private Long combinedCycleTimeSpanId;

    public CombinedCycleSubSpan(List<CycleSubspan> periods) {
        cycleSubspans.addAll(periods);

        size = cycleSubspans.size();
    }

    public CombinedCycleSubSpan(CycleSubspan period) {
        cycleSubspans.add(period);
        size = cycleSubspans.size();
    }

    public CombinedCycleSubSpan() {
    }

    public CombinedCycleSubSpan(int length) {
        this.size = length;
    }

    public Cycle getParentCycle() {
        return parentCycle;
    }

    public void setParentCycle(Cycle parentCycle) {
        this.parentCycle = parentCycle;
    }

    public Duration getTotalDuration() {
        Duration totalDuration = Duration.ofSeconds(0);
        for (CycleSubspan cycleSubSpan : this.cycleSubspans) {
            totalDuration = totalDuration.plus(cycleSubSpan.getDuration());
        }
        return totalDuration;
    }

    public LocalTime getStartTime() {
        return cycleSubspans.stream().toList().get(0).getStartTime();
    }

    public LocalTime getEndTime() {
        List<CycleSubspan> periodList = cycleSubspans.stream().toList();
        return periodList.get(periodList.size() - 1).getEndTime();
    }

    @Override
    public int compareTo(CombinedCycleSubSpan otherCombinedCycleSubSpan) {
        List<CycleSubspan> timetablePeriods1 = getCycleTimeSpansList();
        List<CycleSubspan> timetablePeriods2 = otherCombinedCycleSubSpan.getCycleTimeSpansList();

        CycleSubspan period_1_from_combi_1 = timetablePeriods1.get(0);
        CycleSubspan period_1_from_combi_2 = timetablePeriods2.get(0);
        CycleSubspan period_n_from_combi_1 = timetablePeriods1.get(timetablePeriods1.size()-1);
        CycleSubspan period_n_from_combi_2 = timetablePeriods2.get(timetablePeriods2.size()-1);

        int compareFirstPeriods = period_1_from_combi_1.compareTo(period_1_from_combi_2);
        int compareLastPeriods = period_n_from_combi_1.compareTo(period_n_from_combi_2);
        if (compareFirstPeriods == 0 && compareLastPeriods == 0) return 0;
        if (compareFirstPeriods != 0) return compareFirstPeriods;
        return compareLastPeriods;
    }

    public List<CycleSubspan> getCycleTimeSpansList() {
        return this.cycleSubspans.stream().toList();
    }

    public Stream<CycleSubspan> streamPeriods() {
        return cycleSubspans.stream();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(cycleSubspans);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        CombinedCycleSubSpan otherCombinedCycleSubSpan = (CombinedCycleSubSpan) obj;
        return Objects.equals(cycleSubspans, otherCombinedCycleSubSpan.cycleSubspans);
    }

    @Override
    public String toString() {
        return "Lesson{" +
                "timetablePeriods=" + cycleSubspans +
                ", length=" + size +
                '}';
    }

    public int getCycleDay() {
        return getCycleTimeSpansList().get(0).getZeroIndexedCycleDay();
    }


    public int getSize() {
        return size;
    }


    public Long getCombinedCycleTimeSpanId() {
        return combinedCycleTimeSpanId;
    }

    public void setCombinedCycleTimeSpanId(Long combinedCycleTimeSpanId) {
        this.combinedCycleTimeSpanId = combinedCycleTimeSpanId;
    }

    public DayOfWeek getDayOfWeek() {
        return DayOfWeek.of(getCycleDay()%7+parentCycle.getCycleDayZero().getValue());
    }
}
