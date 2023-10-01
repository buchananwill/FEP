package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.TaskCost;
import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Stream;

/*
* Check the mutability of collections:
* The method getAllLessons() returns a new ArrayList which is a copy of the original list.
* This is good for ensuring the original list isn't modified.
* However, it does not prevent modification of the Lesson objects within the list.
* If Lesson objects are mutable and you want to prevent them from being changed, consider deep copying them or making Lesson immutable.
* */

public class LessonTime implements Comparable<LessonTime>, WorkerGrouping<CycleFactory>{
    private final Set<CycleDivision> cycleDivisions = new HashSet<>();
    private final int size;

    public LessonTime(List<CycleDivision> periods) {
        cycleDivisions.addAll(periods);

        size = cycleDivisions.size();
    }

    public LessonTime(CycleDivision period) {
        cycleDivisions.add(period);
        size = cycleDivisions.size();
    }


    public LessonTime(int length) {
        this.size = length;
    }

    public List<CycleDivision> getTimetablePeriods() {
        return this.cycleDivisions.stream().sorted().toList();
    }

    public LessonTime addTimetablePeriod(CycleDivision cycleDivision) {
        this.cycleDivisions.add(cycleDivision);

        return this;
    }

    public LessonTime removeTimetablePeriod(CycleDivision cycleDivision) {
        this.cycleDivisions.remove(cycleDivision);
        return this;
    }

    public Duration getTotalDuration() {
        Duration totalDuration = Duration.ofSeconds(0);
        for (CycleDivision cycleDivision : this.cycleDivisions) {
            totalDuration = totalDuration.plus(cycleDivision.getDuration());
        }
        return totalDuration;
    }

    public LocalTime getStartTime() {
        return cycleDivisions.stream().sorted(Comparator.naturalOrder()).toList().get(0).getStartTime();
    }

    public LocalTime getEndTime() {
        List<CycleDivision> periodList = cycleDivisions.stream().sorted(Comparator.naturalOrder()).toList();
        return periodList.get(periodList.size() - 1).getEndTime();
    }

    @Override
    public int compareTo(LessonTime otherLessonTime) {
        List<CycleDivision> timetablePeriods1 = getTimetablePeriods();
        List<CycleDivision> timetablePeriods2 = otherLessonTime.getTimetablePeriods();
        return timetablePeriods1.get(0).compareTo(timetablePeriods2.get(0));
    }

    public Stream<CycleDivision> streamPeriods() {
        return cycleDivisions.stream().sorted(Comparator.naturalOrder());
    }

    @Override
    public String toString() {
        return "Lesson{" +
                "timetablePeriods=" + cycleDivisions +
                ", length=" + size +
                '}';
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(cycleDivisions);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        LessonTime otherLessonTime = (LessonTime) obj;
        return Objects.equals(cycleDivisions, otherLessonTime.cycleDivisions);
    }

    public int getCycleDay() {
        return getTimetablePeriods().get(0).getZeroIndexedCycleDay();
    }

    public Set<CycleDivision> getPeriodSet() {
        return new HashSet<>(cycleDivisions);
    }

    @Override
    public Set<Worker<CycleFactory>> getWorkerUnits() {
        return Set.copyOf(cycleDivisions);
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
}
