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


    public Set<CycleTimeSpan> getCycleTimeSpans() {
        return Set.copyOf(cycleTimeSpans);
    }

    public void setCycleTimeSpans(Set<CycleTimeSpan> cycleTimeSpans) {
        this.cycleTimeSpans = new TreeSet<>(cycleTimeSpans);
    }

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "cycle_timespan_combinations",
            joinColumns = @JoinColumn(name = "combined_cycle_timespan_id"),
            inverseJoinColumns = @JoinColumn(name = "cycle_timespan_id")
    )
    private Set<CycleTimeSpan> cycleTimeSpans = new HashSet<>();
    @ManyToOne
    private Cycle parentCycle;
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

    public Cycle getParentCycle() {
        return parentCycle;
    }

    public void setParentCycle(Cycle parentCycle) {
        this.parentCycle = parentCycle;
    }

    public Duration getTotalDuration() {
        Duration totalDuration = Duration.ofSeconds(0);
        for (CycleTimeSpan cycleTimeSpan : this.cycleTimeSpans) {
            totalDuration = totalDuration.plus(cycleTimeSpan.getDuration());
        }
        return totalDuration;
    }

    public LocalTime getStartTime() {
        return cycleTimeSpans.stream().toList().get(0).getStartTime();
    }

    public LocalTime getEndTime() {
        List<CycleTimeSpan> periodList = cycleTimeSpans.stream().toList();
        return periodList.get(periodList.size() - 1).getEndTime();
    }

    @Override
    public int compareTo(CombinedCycleTimeSpan otherCombinedCycleTimeSpan) {
        List<CycleTimeSpan> timetablePeriods1 = getCycleTimeSpansList();
        List<CycleTimeSpan> timetablePeriods2 = otherCombinedCycleTimeSpan.getCycleTimeSpansList();

        CycleTimeSpan period_1_from_combi_1 = timetablePeriods1.get(0);
        CycleTimeSpan period_1_from_combi_2 = timetablePeriods2.get(0);
        CycleTimeSpan period_n_from_combi_1 = timetablePeriods1.get(timetablePeriods1.size()-1);
        CycleTimeSpan period_n_from_combi_2 = timetablePeriods2.get(timetablePeriods2.size()-1);

        int compareFirstPeriods = period_1_from_combi_1.compareTo(period_1_from_combi_2);
        int compareLastPeriods = period_n_from_combi_1.compareTo(period_n_from_combi_2);
        if (compareFirstPeriods == 0 && compareLastPeriods == 0) return 0;
        if (compareFirstPeriods != 0) return compareFirstPeriods;
        return compareLastPeriods;
    }

    public List<CycleTimeSpan> getCycleTimeSpansList() {
        return this.cycleTimeSpans.stream().toList();
    }

    public Stream<CycleTimeSpan> streamPeriods() {
        return cycleTimeSpans.stream();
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
        return getCycleTimeSpansList().get(0).getZeroIndexedCycleDay();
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
