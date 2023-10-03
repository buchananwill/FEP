package com.futuredyme.Data.Scheduling.Models;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.TaskCost;
import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import jakarta.persistence.*;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Stream;


@Entity
public class CombinedCycleTimeSpan implements Comparable<CombinedCycleTimeSpan>, WorkerGrouping<CycleFactory>{


    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "cycle_timespan_combinations",
            joinColumns = @JoinColumn(name = "combined_cycle_timespan_id"),
            inverseJoinColumns = @JoinColumn(name = "cycle_timespan_id")
    )
    private Set<CycleTimeSpan> cycleTimeSpans = new HashSet<>();

    private int size;

    @Id
    @GeneratedValue
    private Long combinedCycleTimeSpanId;

    public CombinedCycleTimeSpan(List<CycleTimeSpan> periods) {
        cycleTimeSpans.addAll(periods);

        size = cycleTimeSpans.size();
    }

    public CombinedCycleTimeSpan(CycleTimeSpan period) {
        cycleTimeSpans.add(period);
        size = cycleTimeSpans.size();
    }

    public CombinedCycleTimeSpan() {
    }

    public CombinedCycleTimeSpan(int length) {
        this.size = length;
    }

    public CombinedCycleTimeSpan addTimetablePeriod(CycleTimeSpan cycleTimeSpan) {
        this.cycleTimeSpans.add(cycleTimeSpan);

        return this;
    }

    public CombinedCycleTimeSpan removeTimetablePeriod(CycleTimeSpan cycleTimeSpan) {
        this.cycleTimeSpans.remove(cycleTimeSpan);
        return this;
    }

    public Duration getTotalDuration() {
        Duration totalDuration = Duration.ofSeconds(0);
        for (CycleTimeSpan cycleTimeSpan : this.cycleTimeSpans) {
            totalDuration = totalDuration.plus(cycleTimeSpan.getDuration());
        }
        return totalDuration;
    }

    public LocalTime getStartTime() {
        return cycleTimeSpans.stream().sorted(Comparator.naturalOrder()).toList().get(0).getStartTime();
    }

    public LocalTime getEndTime() {
        List<CycleTimeSpan> periodList = cycleTimeSpans.stream().sorted(Comparator.naturalOrder()).toList();
        return periodList.get(periodList.size() - 1).getEndTime();
    }

    @Override
    public int compareTo(CombinedCycleTimeSpan otherCombinedCycleTimeSpan) {
        List<CycleTimeSpan> timetablePeriods1 = getTimetablePeriods();
        List<CycleTimeSpan> timetablePeriods2 = otherCombinedCycleTimeSpan.getTimetablePeriods();
        return timetablePeriods1.get(0).compareTo(timetablePeriods2.get(0));
    }

    public List<CycleTimeSpan> getTimetablePeriods() {
        return this.cycleTimeSpans.stream().sorted().toList();
    }

    public Stream<CycleTimeSpan> streamPeriods() {
        return cycleTimeSpans.stream().sorted(Comparator.naturalOrder());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(cycleTimeSpans);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        CombinedCycleTimeSpan otherCombinedCycleTimeSpan = (CombinedCycleTimeSpan) obj;
        return Objects.equals(cycleTimeSpans, otherCombinedCycleTimeSpan.cycleTimeSpans);
    }

    @Override
    public String toString() {
        return "Lesson{" +
                "timetablePeriods=" + cycleTimeSpans +
                ", length=" + size +
                '}';
    }

    public int getCycleDay() {
        return getTimetablePeriods().get(0).getZeroIndexedCycleDay();
    }

    public Set<CycleTimeSpan> getPeriodSet() {
        return new HashSet<>(cycleTimeSpans);
    }

    @Override
    public Set<Worker<CycleFactory>> getWorkerUnits() {
        return Set.copyOf(cycleTimeSpans);
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public TaskCost calculateMaxWorkerCost(TaskRequest<CycleFactory> taskRequest) {
        CycleFactory cycleFactory = (CycleFactory) taskRequest.getTaskSource();
        double cost = cycleFactory.offerFee(this);
        return new TaskCost(cost);
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<CycleFactory> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<CycleFactory> taskRequest) {
        CycleFactory taskSource = (CycleFactory) taskRequest.getTaskSource();
        double fee = taskSource.offerFee(this);
        return new TaskCost(fee);
    }

    public Long getCombinedCycleTimeSpanId() {
        return combinedCycleTimeSpanId;
    }

    public void setCombinedCycleTimeSpanId(Long combinedCycleTimeSpanId) {
        this.combinedCycleTimeSpanId = combinedCycleTimeSpanId;
    }
}
