package com.futuredyme.Data.Generic.Scheduling.Models;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.TaskCost;
import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import jakarta.persistence.*;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Stream;


@Entity
public class CombinedCycleSubSpan implements Comparable<CombinedCycleSubSpan>, WorkerGrouping<CycleFactory>{


    public Set<CycleSubSpan> getCycleTimeSpans() {
        return Set.copyOf(cycleSubSpans);
    }

    public void setCycleTimeSpans(Set<CycleSubSpan> cycleSubSpans) {
        this.cycleSubSpans = new TreeSet<>(cycleSubSpans);
    }

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "cycle_subspan_combinations",
            joinColumns = @JoinColumn(name = "combined_cycle_subspan_id"),
            inverseJoinColumns = @JoinColumn(name = "cycle_subspan_id")
    )
    private Set<CycleSubSpan> cycleSubSpans = new HashSet<>();
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Cycle parentCycle;
    private int size;
    @Id
    @GeneratedValue
    private Long combinedCycleTimeSpanId;

    public CombinedCycleSubSpan(List<CycleSubSpan> periods) {
        cycleSubSpans.addAll(periods);

        size = cycleSubSpans.size();
    }

    public CombinedCycleSubSpan(CycleSubSpan period) {
        cycleSubSpans.add(period);
        size = cycleSubSpans.size();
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
        for (CycleSubSpan cycleSubSpan : this.cycleSubSpans) {
            totalDuration = totalDuration.plus(cycleSubSpan.getDuration());
        }
        return totalDuration;
    }

    public LocalTime getStartTime() {
        return cycleSubSpans.stream().toList().get(0).getStartTime();
    }

    public LocalTime getEndTime() {
        List<CycleSubSpan> periodList = cycleSubSpans.stream().toList();
        return periodList.get(periodList.size() - 1).getEndTime();
    }

    @Override
    public int compareTo(CombinedCycleSubSpan otherCombinedCycleSubSpan) {
        List<CycleSubSpan> timetablePeriods1 = getCycleTimeSpansList();
        List<CycleSubSpan> timetablePeriods2 = otherCombinedCycleSubSpan.getCycleTimeSpansList();

        CycleSubSpan period_1_from_combi_1 = timetablePeriods1.get(0);
        CycleSubSpan period_1_from_combi_2 = timetablePeriods2.get(0);
        CycleSubSpan period_n_from_combi_1 = timetablePeriods1.get(timetablePeriods1.size()-1);
        CycleSubSpan period_n_from_combi_2 = timetablePeriods2.get(timetablePeriods2.size()-1);

        int compareFirstPeriods = period_1_from_combi_1.compareTo(period_1_from_combi_2);
        int compareLastPeriods = period_n_from_combi_1.compareTo(period_n_from_combi_2);
        if (compareFirstPeriods == 0 && compareLastPeriods == 0) return 0;
        if (compareFirstPeriods != 0) return compareFirstPeriods;
        return compareLastPeriods;
    }

    public List<CycleSubSpan> getCycleTimeSpansList() {
        return this.cycleSubSpans.stream().toList();
    }

    public Stream<CycleSubSpan> streamPeriods() {
        return cycleSubSpans.stream();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(cycleSubSpans);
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
        return Objects.equals(cycleSubSpans, otherCombinedCycleSubSpan.cycleSubSpans);
    }

    @Override
    public String toString() {
        return "Lesson{" +
                "timetablePeriods=" + cycleSubSpans +
                ", length=" + size +
                '}';
    }

    public int getCycleDay() {
        return getCycleTimeSpansList().get(0).getZeroIndexedCycleDay();
    }

    @Override
    public Set<Worker<CycleFactory>> getWorkerUnits() {
        return Set.copyOf(cycleSubSpans);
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

    public DayOfWeek getDayOfWeek() {
        return DayOfWeek.of(getCycleDay()%7+parentCycle.getCycleDayZero().getValue());
    }
}
