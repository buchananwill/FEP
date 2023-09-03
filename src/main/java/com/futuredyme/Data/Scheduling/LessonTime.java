package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.TaskCost;
import com.futuredyme.Data.HungarianAuction.Elements.TaskOffering;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.Tessellation.SubDomain;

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

public class LessonTime implements Comparable<LessonTime>, WorkerGrouping<CycleFactory>, SubDomain<TimetablePeriod> {
    private final Set<TimetablePeriod> timetablePeriods = new HashSet<>();
    private final int size;

    public LessonTime(List<TimetablePeriod> periods) {
        timetablePeriods.addAll(periods);

        size = timetablePeriods.size();
    }

    public LessonTime(TimetablePeriod period) {
        timetablePeriods.add(period);
        size = timetablePeriods.size();
    }


    public LessonTime(int length) {
        this.size = length;
    }

    public List<TimetablePeriod> getTimetablePeriods() {
        return this.timetablePeriods.stream().sorted().toList();
    }

    public LessonTime addTimetablePeriod(TimetablePeriod timetablePeriod) {
        this.timetablePeriods.add(timetablePeriod);

        return this;
    }

    public LessonTime removeTimetablePeriod(TimetablePeriod timetablePeriod) {
        this.timetablePeriods.remove(timetablePeriod);
        return this;
    }

    public Duration getTotalDuration() {
        Duration totalDuration = Duration.ofSeconds(0);
        for (TimetablePeriod timetablePeriod : this.timetablePeriods) {
            totalDuration = totalDuration.plus(timetablePeriod.getDuration());
        }
        return totalDuration;
    }

    public LocalTime getStartTime() {
        return timetablePeriods.stream().sorted(Comparator.naturalOrder()).toList().get(0).getStartTime();
    }

    public LocalTime getEndTime() {
        List<TimetablePeriod> periodList = timetablePeriods.stream().sorted(Comparator.naturalOrder()).toList();
        return periodList.get(periodList.size() - 1).getEndTime();
    }

    @Override
    public int compareTo(LessonTime otherLessonTime) {
        List<TimetablePeriod> timetablePeriods1 = getTimetablePeriods();
        List<TimetablePeriod> timetablePeriods2 = otherLessonTime.getTimetablePeriods();
        return timetablePeriods1.get(0).compareTo(timetablePeriods2.get(0));
    }

    public Stream<TimetablePeriod> streamPeriods() {
        return timetablePeriods.stream().sorted(Comparator.naturalOrder());
    }

    @Override
    public String toString() {
        return "Lesson{" +
                "timetablePeriods=" + timetablePeriods +
                ", length=" + size +
                '}';
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(timetablePeriods);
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
        return Objects.equals(timetablePeriods, otherLessonTime.timetablePeriods);
    }

    public int getCycleDay() {
        return getTimetablePeriods().get(0).getZeroIndexedCycleDay();
    }

    public boolean fits(Set<TimetablePeriod> residual) {
        return streamPeriods().allMatch(residual::contains);
    }

    @Override
    public Set<TimetablePeriod> getUnits() {
        return getPeriodSet();
    }

    public Set<TimetablePeriod> getPeriodSet() {
        return new HashSet<>(timetablePeriods);
    }

    @Override
    public Set<Worker<CycleFactory>> getWorkerUnits() {
        return new HashSet<>(timetablePeriods);
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public TaskCost calculateMaxWorkerCost(TaskOffering<CycleFactory> taskOffering) {
        CycleFactory cycleFactory = (CycleFactory) taskOffering.getTaskSource();
        double cost = cycleFactory.offerFee(this);
        return new TaskCost(cost);
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskOffering<CycleFactory> taskOffering) {
        return null;
    }

    @Override
    public TaskCost calculateTotalCost(TaskOffering<CycleFactory> taskOffering) {
        CycleFactory taskSource = (CycleFactory) taskOffering.getTaskSource();
        double fee = taskSource.offerFee(this);
        return new TaskCost(fee);
    }
}
