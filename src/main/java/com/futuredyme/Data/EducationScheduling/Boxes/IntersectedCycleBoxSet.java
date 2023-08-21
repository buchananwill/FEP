package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Capacity;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

public class IntersectedCycleBoxSet<P extends Person> implements TessellationBox<TimetablePeriod> {

    protected static final AtomicInteger containerCount = new AtomicInteger();
    protected final int id;

    protected final Set<LessonCycleBox<P>> intersectingBoxes = new HashSet<>();

    public IntersectedCycleBoxSet() {
        id = containerCount.incrementAndGet();
    }

    public Capacity<TimetablePeriod> projectIntersection(LessonCycleBox<P> candidateBox) {
        Capacity<TimetablePeriod> candidateResidual = candidateBox.getResidual();
        Capacity<TimetablePeriod> residual = getResidual();
        return residual.getIntersectionOfCapacities(candidateResidual);
    }

    public boolean alignBox(LessonCycleBox<P> boxToSync) {
        return intersectingBoxes.add(boxToSync);
    }

    public boolean unAlignBox(LessonCycleBox<P> boxToUnSync) {
        return intersectingBoxes.remove(boxToUnSync);
    }

    private Capacity<TimetablePeriod> getIntersectedCapacity(
            Function<LessonCycleBox<P>, Capacity<TimetablePeriod>> capacityExtractor) {
        if (intersectingBoxes.isEmpty()) return new PeriodCapacity(0, new HashSet<>());
        ArrayList<LessonCycleBox<P>> lessonCycleBoxes = new ArrayList<>(intersectingBoxes);
        LessonCycleBox<P> firstLessonCycleBox = lessonCycleBoxes.get(0);
        PeriodCapacity intersectedCapacity = new PeriodCapacity(firstLessonCycleBox.size(), capacityExtractor.apply(firstLessonCycleBox).getShape());

        for (int nextCycleBoxIndex = 1; nextCycleBoxIndex < lessonCycleBoxes.size(); nextCycleBoxIndex++) {
            LessonCycleBox<P> nextLessonCycleBox = lessonCycleBoxes.get(nextCycleBoxIndex);
            intersectedCapacity = (PeriodCapacity) intersectedCapacity.getIntersectionOfCapacities(capacityExtractor.apply(nextLessonCycleBox));
        }
        return intersectedCapacity;
    }

    @Override
    public int countBoxIntersections() {
        return intersectingBoxes.size();
    }

    @Override
    public Capacity<TimetablePeriod> getTotalCapacity() {
        return getIntersectedCapacity(LessonCycleBox::getTotalCapacity);

    }

    @Override
    public Capacity<TimetablePeriod> getOccupied() {
        return getIntersectedCapacity(LessonCycleBox::getOccupied);
    }

    @Override
    public Capacity<TimetablePeriod> getResidual() {
        return getIntersectedCapacity(LessonCycleBox::getResidual);
    }

    @Override
    public boolean contains(CanTessellate<TimetablePeriod> iCanTessellate) {
        Set<CanTessellate<TimetablePeriod>> contents = getContents();
        return contents.contains(iCanTessellate);
    }

    @Override
    public boolean excludes(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (!(iCanTessellate instanceof LessonCycle candidateLessonCycle)) return true;
        Capacity<TimetablePeriod> residual = getResidual();
        if (candidateLessonCycle.getNumPeriods() > residual.getSize()) return true;
        return !((LessonCycle) iCanTessellate).stream().allMatch(timetablePeriod -> residual.getShape().contains(timetablePeriod));
    }

    @Override
    public boolean couldInclude(CanTessellate<TimetablePeriod> iCanTessellate) {
        return !excludes(iCanTessellate);
    }

    @Override
    public boolean add(CanTessellate<TimetablePeriod> iCanTessellate) {
        boolean alteration = false;
        LessonCycle lessonCycle = (LessonCycle) iCanTessellate;
        if (couldInclude(iCanTessellate)) {
            for (LessonCycleBox<P> pLessonCycleBox : intersectingBoxes) {
                alteration = pLessonCycleBox.add(lessonCycle) || alteration;
            }
        }
        return alteration;
    }

    @Override
    public boolean remove(CanTessellate<TimetablePeriod> iCanTessellate) {
        boolean alteration = false;
        LessonCycle lessonCycle = (LessonCycle) iCanTessellate;
            for (LessonCycleBox<P> pLessonCycleBox : intersectingBoxes) {
                alteration = alteration || pLessonCycleBox.remove(lessonCycle);
            }
        return alteration;
    }

    @Override
    public Set<CanTessellate<TimetablePeriod>> getContents() {
        return intersectingBoxes.stream()
                .map(LessonCycleBox::getContents)
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
    }

    @Override
    public List<CanTessellate<TimetablePeriod>> getOwnersOf(TimetablePeriod tessellationUnit) {
        return intersectingBoxes.stream()
                .filter(pLessonCycleBox -> !getOwnersOf(tessellationUnit).isEmpty())
                .map(pLessonCycleBox -> pLessonCycleBox.getOwnersOf(tessellationUnit))
                .flatMap(Collection::stream)
                .toList();

    }

    @Override
    public int compareTo(TessellationBox<TimetablePeriod> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getResidual().getSize() - otherTessellationBox.getResidual().getSize();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }


}
