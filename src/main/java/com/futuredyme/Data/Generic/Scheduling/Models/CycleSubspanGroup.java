package com.futuredyme.Data.Generic.Scheduling.Models;

import jakarta.persistence.*;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;



@Entity
public class CycleSubspanGroup implements Comparable<CycleSubspanGroup>{


    public Set<CycleSubspan> getCycleSubSpans() {
        return cycleSubspanJoins.stream().map(CycleSubspanJoin::getCycleSubspan).collect(Collectors.toSet());
    }

    public void setCycleSubspanJoins(Set<CycleSubspan> cycleSubspans) {
        this.cycleSubspanJoins = new TreeSet<>(cycleSubspans);
    }

    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(
            name = "cycle_subspan_combinations",
            joinColumns = @JoinColumn(name = "combined_cycle_subspan_id"),
            inverseJoinColumns = @JoinColumn(name = "cycle_subspan_id")
    )
    private Set<CycleSubspanJoin> cycleSubspanJoins = new HashSet<>();
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private Cycle parentCycle;
    private int size;
    @Id
    @GeneratedValue
    private Long combinedCycleSubSpanId;

    public CycleSubspanGroup(List<CycleSubspan> periods) {
        cycleSubspanJoins.addAll(periods);

        size = cycleSubspanJoins.size();
    }

    public CycleSubspanGroup(CycleSubspan period) {
        cycleSubspanJoins.add(period);
        size = cycleSubspanJoins.size();
    }

    public CycleSubspanGroup() {
    }

    public CycleSubspanGroup(int length) {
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
        for (CycleSubspan cycleSubSpan : this.cycleSubspanJoins) {
            totalDuration = totalDuration.plus(cycleSubSpan.getDuration());
        }
        return totalDuration;
    }

    public LocalTime getStartTime() {
        return getCycleSubSpans().stream().sorted().toList().get(0).getStartTime();
    }

    public LocalTime getEndTime() {
        List<CycleSubspan> periodList = getCycleSubSpans().stream().sorted().toList();
        return periodList.get(periodList.size() - 1).getEndTime();
    }

    @Override
    public int compareTo(CycleSubspanGroup otherCycleSubspanGroup) {
        if (otherCycleSubspanGroup.equals(this)) return 0;
        List<CycleSubspan> timetablePeriods1 = getCycleTimeSpansList();
        List<CycleSubspan> timetablePeriods2 = otherCycleSubspanGroup.getCycleTimeSpansList();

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
        return this.cycleSubspanJoins.stream().toList();
    }

    public Stream<CycleSubspan> streamPeriods() {
        return cycleSubspanJoins.stream();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(cycleSubspanJoins);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        CycleSubspanGroup otherCycleSubspanGroup = (CycleSubspanGroup) obj;
        return Objects.equals(cycleSubspanJoins, otherCycleSubspanGroup.cycleSubspanJoins);
    }

    @Override
    public String toString() {
        return "Lesson{" +
                "timetablePeriods=" + cycleSubspanJoins +
                ", length=" + size +
                '}';
    }

    public int getCycleDay() {
        return getCycleTimeSpansList().get(0).getZeroIndexedCycleDay();
    }


    public int getSize() {
        return size;
    }


    public Long getCombinedCycleSubSpanId() {
        return combinedCycleSubSpanId;
    }

    public void setCombinedCycleSubSpanId(Long combinedCycleTimeSpanId) {
        this.combinedCycleSubSpanId = combinedCycleTimeSpanId;
    }

    public DayOfWeek getDayOfWeek() {
        return DayOfWeek.of(getCycleDay()%7+parentCycle.getCycleDayZero().getValue());
    }
}
