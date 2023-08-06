package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.EducationScheduling.LessonCycle;
import com.futuredyme.Data.HungarianAuction.TaskCost;
import com.futuredyme.Data.HungarianAuction.TaskOffering;
import com.futuredyme.Data.HungarianAuction.TaskSource;
import com.futuredyme.Data.HungarianAuction.Worker;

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

public class LessonTime extends Worker<LessonCycle.Factory> implements Comparable<LessonTime> {
    private final List<TimetablePeriod> timetablePeriods = new ArrayList<>();
    private final int length;

    public LessonTime(List<TimetablePeriod> periods) {
        timetablePeriods.addAll(periods);
        Collections.sort(this.timetablePeriods);
        length = timetablePeriods.size();
    }

    public LessonTime(TimetablePeriod period) {
        timetablePeriods.add(period);
        length = timetablePeriods.size();
    }


    public LessonTime(int length) {
        this.length = length;
    }

    public List<TimetablePeriod> getTimetablePeriods() {
        return new ArrayList<>(this.timetablePeriods);
    }

    public LessonTime addTimetablePeriod(TimetablePeriod timetablePeriod) {
        this.timetablePeriods.add(timetablePeriod);
        Collections.sort(this.timetablePeriods);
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
        return this.timetablePeriods.get(0).getStartTime();
    }

    public LocalTime getEndTime() {
        return this.timetablePeriods.get(this.timetablePeriods.size() - 1).getEndTime();
    }

    @Override
    public int compareTo(LessonTime otherLessonTime) {
        return timetablePeriods.get(0).compareTo(otherLessonTime.timetablePeriods.get(0));
    }

    public int length() {
        return this.length;
    }

    public Stream<TimetablePeriod> streamPeriods() {
        return timetablePeriods.stream();
    }

    @Override
    public String toString() {
        return "Lesson{" +
                "timetablePeriods=" + timetablePeriods +
                ", length=" + length +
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
        return timetablePeriods.get(0).cycleDay();
    }

    public boolean fits(Set<TimetablePeriod> residual) {
        return streamPeriods().allMatch(residual::contains);
    }


    @Override
    public TaskCost calculateBaseCost(TaskOffering<LessonCycle.Factory> taskOffering) {
        LessonCycle.Factory cycleFactory = taskOffering.getTask();
        double cost = cycleFactory.offerFee(this);
        return new TaskCost(cost);
    }
}
