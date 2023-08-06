package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Capacity;

import java.util.*;
import java.util.stream.Collectors;

public class SubjectCycleBox extends LessonCycleSet<AcademicSubject> implements TessellationBox<TimetablePeriod> {

    private final AcademicSubject AcademicSubject;

    private final Capacity<TimetablePeriod> periodCapacity;


    public SubjectCycleBox(AcademicSubject academicSubject, Capacity<TimetablePeriod> periodCapacity) {
        super();
        AcademicSubject = academicSubject;
        this.periodCapacity = periodCapacity;
    }

    @Override
    public boolean overlaps(LessonCycle lessonCycle) {
        if (lessonCycle.getSubject().equals(AcademicSubject))
            return super.overlaps(lessonCycle);
        else return false;
    }

    @Override
    public boolean add(LessonCycle lessonCycle) {
        if (!overlaps(lessonCycle))
            return super.add(lessonCycle);
        else return false;
    }

    @Override
    public boolean addAll(Collection<LessonCycle> lessonCycleList) {
        List<Boolean> successList = new ArrayList<>();
        lessonCycleList.forEach(
                lessonCycle -> successList.add(
                        this.add(lessonCycle)
                )
        );
        return successList.stream().allMatch(aBoolean -> aBoolean);
    }

    @Override
    public boolean remove(LessonCycle lessonCycle) {
        return super.remove(lessonCycle);
    }

    public AcademicSubject getSubject() {
        return AcademicSubject;
    }


    @Override
    public Capacity<TimetablePeriod> getTotalCapacity() {
        return periodCapacity;
    }

    @Override
    public Capacity<TimetablePeriod> getOccupied() {
        return new PeriodCapacity(
                lessonCycles.stream()
                        .map(LessonCycle::getNumPeriods)
                        .mapToInt(Integer::intValue)
                        .sum(),
                lessonCycles.stream()
                        .flatMap(LessonCycle::stream)
                        .collect(Collectors.toSet())
        );
    }

    @Override
    public Capacity<TimetablePeriod> getResidual() {
        Capacity<TimetablePeriod> total = getTotalCapacity();
        Capacity<TimetablePeriod> occupied = getOccupied();
        return new PeriodCapacity(
                total.getSize()-occupied.getSize(),
                total.getShape()
                        .stream()
                        .filter(occupied.getShape()::contains)
                        .collect(Collectors.toSet())
                );
    }

    @Override
    public boolean contains(CanTessellate<TimetablePeriod> iCanTessellate) {
        return getContents().contains(iCanTessellate);
    }

    @Override
    public boolean excludes(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (!(iCanTessellate instanceof LessonCycle)) return true;
        LessonCycle candidateLessonCycle = (LessonCycle) iCanTessellate;
        if (candidateLessonCycle.getNumPeriods() > getResidual().getSize()) return true;
        else return overlaps(candidateLessonCycle);
    }

    @Override
    public boolean couldInclude(CanTessellate<TimetablePeriod> iCanTessellate) {
        if(excludes(iCanTessellate)) return false;
        return true;
    }

    @Override
    public boolean add(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (excludes(iCanTessellate)) return false;
        LessonCycle lessonCycle = (LessonCycle) iCanTessellate;
        return this.add(lessonCycle);
    }

    @Override
    public boolean remove(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (iCanTessellate instanceof LessonCycle)
        return this.remove((LessonCycle) iCanTessellate);
        else return false;
    }

    @Override
    public Set<CanTessellate<TimetablePeriod>> getContents() {
        return new HashSet<>(lessonCycles);
    }


    @Override
    public int compareTo(TessellationBox<TimetablePeriod> o) {
        if (this.equals(o)) return 0;
        if (!(o instanceof SubjectCycleBox)) throw new IllegalArgumentException(o + "Must compare to same type of box." + this);
        SubjectCycleBox otherSCBox = (SubjectCycleBox) o;
        int capacityComparison = this.getResidual().getSize() - o.getResidual().getSize();
        return capacityComparison == 0 ? this.id - otherSCBox.id : capacityComparison;
    }
}
