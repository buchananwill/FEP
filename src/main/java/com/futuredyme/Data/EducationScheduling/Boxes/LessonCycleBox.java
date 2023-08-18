package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Capacity;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class LessonCycleBox<P extends Person> implements TessellationBox<TimetablePeriod> {

    protected static final AtomicInteger containerCount = new AtomicInteger();

    protected final int id;
    protected final Set<LessonCycle> lessonCycleSet = new HashSet<>();
    protected final Capacity<TimetablePeriod> periodCapacity;

    public LessonCycleBox(PeriodCapacity periodCapacity) {
        this.id = containerCount.incrementAndGet();
        this.periodCapacity = periodCapacity;
    }

    public boolean add(LessonCycle lessonCycle) {
        if (overlaps(lessonCycle)) return false;
        lessonCycleSet.add(lessonCycle);
        return true;
    }    public boolean overlaps(LessonCycle lessonCycle) {
        Set<TimetablePeriod> allPeriods = getAllPeriods();
        return lessonCycle.stream().anyMatch(allPeriods::contains);
    }

    public int size() {
        return lessonCycleSet.size();
    }

    public int countPeriods() {
        return getAllPeriods().size();
    }

    private Set<TimetablePeriod> getAllPeriods() {
        return lessonCycleSet.stream().flatMap(LessonCycle::stream).collect(Collectors.toSet());
    }    public boolean remove(LessonCycle lessonCycle) {
        return lessonCycleSet.remove(lessonCycle);
    }

    public Set<LessonCycle> getAll() {
        return new HashSet<>(lessonCycleSet);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof LessonCycleBox<?> otherCycleSet)) return false;
        return id == otherCycleSet.id;
    }

    @Override
    public String toString() {
        return "Box " + id;
//        String cyclesAsString = "";
//
//        for (LessonCycle cycle : lessonCycles) {
//            cyclesAsString = cyclesAsString.concat("\n " + cycle);
//        }
//
//        return "\n CycleSet{" + cyclesAsString + '}';
    }

    @Override
    public int compareTo(TessellationBox<TimetablePeriod> object) {
        if (this.equals(object)) return 0;
        if (!(object instanceof LessonCycleBox<?> otherSCBox))
            throw new IllegalArgumentException(object + "Must compare to same type of box." + this);
        int capacityComparison = this.getResidual().getSize() - object.getResidual().getSize();
        return capacityComparison == 0 ? this.id - otherSCBox.id : capacityComparison;
    }



    @Override
    public Capacity<TimetablePeriod> getTotalCapacity() {
        return periodCapacity;
    }

    @Override
    public Capacity<TimetablePeriod> getOccupied() {
        return new PeriodCapacity(lessonCycleSet.stream().map(LessonCycle::getNumPeriods).mapToInt(Integer::intValue).sum(), lessonCycleSet.stream().flatMap(LessonCycle::stream).collect(Collectors.toSet()));
    }

    @Override
    public Capacity<TimetablePeriod> getResidual() {
        Capacity<TimetablePeriod> total = getTotalCapacity();
        Capacity<TimetablePeriod> occupied = getOccupied();
        return new PeriodCapacity(total.getSize() - occupied.getSize(), total.getShape().stream().filter(tp -> !occupied.getShape().contains(tp)).collect(Collectors.toSet()));
    }

    @Override
    public boolean contains(CanTessellate<TimetablePeriod> iCanTessellate) {
        return getContents().contains(iCanTessellate);
    }

    @Override
    public boolean excludes(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (!(iCanTessellate instanceof LessonCycle candidateLessonCycle)) return true;
        if (candidateLessonCycle.getNumPeriods() > getResidual().getSize()) return true;
        else return overlaps(candidateLessonCycle);
    }

    @Override
    public boolean couldInclude(CanTessellate<TimetablePeriod> iCanTessellate) {
        return !excludes(iCanTessellate);
    }

    @Override
    public boolean add(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (excludes(iCanTessellate)) return false;
        LessonCycle lessonCycle = (LessonCycle) iCanTessellate;
        return this.add(lessonCycle);
    }

    @Override
    public boolean remove(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (iCanTessellate instanceof LessonCycle) return this.remove((LessonCycle) iCanTessellate);
        else return false;
    }

    @Override
    public Set<CanTessellate<TimetablePeriod>> getContents() {
        return new HashSet<>(lessonCycleSet);
    }


    public void addAll(Set<LessonCycle> lessonCycles) {
        lessonCycles.forEach(this::add);
    }
}
