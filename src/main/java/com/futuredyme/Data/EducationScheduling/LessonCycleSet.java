package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.Scheduling.TimetablePeriod;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public abstract class LessonCycleSet<T> implements ILessonCycleSet{

    protected static final AtomicInteger containerCount = new AtomicInteger();

    protected final int id;
    protected final Set<LessonCycle> lessonCycles = new HashSet<>();

    public LessonCycleSet() {
        this.id = containerCount.incrementAndGet();
    }

    @Override
    public boolean overlaps(LessonCycle lessonCycle) {
        Set<TimetablePeriod> allPeriods = getAllPeriods();
        return lessonCycle.stream().anyMatch(allPeriods::contains);
    }

    private Set<TimetablePeriod> getAllPeriods() {
        return lessonCycles.stream().flatMap(LessonCycle::stream).collect(Collectors.toSet());
    }

    @Override
    public boolean add(LessonCycle lessonCycle) {
        if (overlaps(lessonCycle)) return false;
        lessonCycles.add(lessonCycle);
        return true;
    }

    @Override
    public boolean remove(LessonCycle lessonCycle) {
        return lessonCycles.remove(lessonCycle);
    }

    public int size() {
        return lessonCycles.size();
    }

    public int countPeriods(){
        return getAllPeriods().size();
    }

    public List<LessonCycle> getAll() {
        return lessonCycles.stream().toList();
    }

    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        LessonCycleSet<?> otherCycleSet = (LessonCycleSet<?>) obj;
        return id == otherCycleSet.id;
    }

    @Override
    public String toString() {
        String cyclesAsString = "";

        for (LessonCycle cycle:lessonCycles
             ) {
            cyclesAsString = cyclesAsString.concat("\n " + cycle);
        }

        return  "\n CycleSet{" +
                cyclesAsString +
                '}';
    }
}
