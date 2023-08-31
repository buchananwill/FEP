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

/** SingleLayerCycleBox is the base case for the nested structure of LessonCycle allocation dependencies. 
 * SingleLayerCycleBox comprises the full set of all LessonCycles attended by subscribers to the box, i.e.
 * this box is a single layer slice through the organisation's scheduling structure.
 * */
public class SingleLayerCycleBox<P extends Person> implements TessellationBox<TimetablePeriod> {

    protected static final AtomicInteger containerCount = new AtomicInteger();

    protected final int id;

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    protected String description;
    protected final Set<LessonCycle> lessonCycleSet = new HashSet<>();
    protected final Capacity<TimetablePeriod> periodCapacity;

    public int getMinimumStudentVacancy() {
        int i = lessonCycleSet.stream().mapToInt(LessonCycle::getVacancies).min().orElse(0);
        return i;
    }

    public SingleLayerCycleBox(PeriodCapacity periodCapacity) {
        this.id = containerCount.incrementAndGet();
        this.periodCapacity = periodCapacity;
        setDescription("Box " + id);
    }

    public boolean add(LessonCycle lessonCycle) {
        if (overlaps(lessonCycle)) return false;
        lessonCycleSet.add(lessonCycle);
        setDescription(lessonCycle.getCourse().getCurriculum().academicLevel().toString() + " #" + id);
        return true;
    }
    public boolean overlaps(LessonCycle lessonCycle) {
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
        if (!(obj instanceof SingleLayerCycleBox<?> otherCycleSet)) return false;
        return id == otherCycleSet.id;
    }

    @Override
    public String toString() {
        return description;
//        String cyclesAsString = "";
//
//        for (LessonCycle cycle : lessonCycles) {
//            cyclesAsString = cyclesAsString.concat("\n " + cycle);
//        }
//
//        return "\n CycleSet{" + cyclesAsString + '}';
    }

    @Override
    public int compareTo(TessellationBox<TimetablePeriod> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getResidual().getSize() - otherTessellationBox.getResidual().getSize();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }


    @Override
    public int countBoxIntersections() {
        return 1;
    }

    @Override
    public Capacity<TimetablePeriod> getTotalCapacity() {
        return periodCapacity;
    }

    @Override
    public Capacity<TimetablePeriod> getOccupied() {
        return new PeriodCapacity(lessonCycleSet.stream().flatMap(LessonCycle::stream).collect(Collectors.toSet()));
    }

    @Override
    public Capacity<TimetablePeriod> getResidual() {
        Capacity<TimetablePeriod> total = getTotalCapacity();
        Capacity<TimetablePeriod> occupied = getOccupied();
        return new PeriodCapacity(total.getShape().stream().filter(tp -> !occupied.getShape().contains(tp)).collect(Collectors.toSet()));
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

    @Override
    public List<CanTessellate<TimetablePeriod>> getOwnersOf(TimetablePeriod tessellationUnit) {
        return lessonCycleSet.stream()
                .filter(lessonCycle -> lessonCycle.stream()
                        .anyMatch(timetablePeriod -> timetablePeriod.equals(tessellationUnit)))
                .map(lessonCycle -> (CanTessellate<TimetablePeriod>) lessonCycle)
                .toList();
    }


    public void addAll(Collection<LessonCycle> lessonCycles) {
        lessonCycles.forEach(this::add);
    }
}
