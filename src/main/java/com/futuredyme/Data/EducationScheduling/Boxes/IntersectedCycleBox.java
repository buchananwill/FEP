package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Capacity;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Controls the allocation availability of cycles that synchronise attendance across individuals with diverging CycleBoxes.
 * (This is the majority of LessonCycles.)
 * Examples: FormGroupBox (unless students are exactly aligned their attendance), YearGroupCycleBox
 * */
public class IntersectedCycleBox<P extends Person> implements TessellationBox<TimetablePeriod> {

    protected static final AtomicInteger containerCount = new AtomicInteger();
    protected final int id;

    protected final Set<CanTessellate<TimetablePeriod>> intersectedCycles = new HashSet<>();

    protected final Set<TessellationBox<TimetablePeriod>> intersectingBoxes = new HashSet<TessellationBox<TimetablePeriod>>();

    public IntersectedCycleBox() {
        id = containerCount.incrementAndGet();
    }

    public Capacity<TimetablePeriod> projectIntersection(UnifiedCycleBox<P> candidateBox) {
        Capacity<TimetablePeriod> candidateResidual = candidateBox.getResidual();
        Capacity<TimetablePeriod> residual = getResidual();
        return residual.getIntersectionOfCapacities(candidateResidual);
    }

    public boolean alignBox(TessellationBox<TimetablePeriod> boxToAlign) {
        boolean boxAligned = intersectingBoxes.add(boxToAlign);
        if (boxAligned && !intersectedCycles.isEmpty()) {
            intersectedCycles.forEach(boxToAlign::add);
        }
        return boxAligned;
    }

    public boolean unAlignBox(UnifiedCycleBox<P> boxToUnAlign) {
        boolean boxUnaligned = intersectingBoxes.remove(boxToUnAlign);
        if (boxUnaligned && !intersectedCycles.isEmpty()) {
            intersectedCycles.forEach(boxToUnAlign::remove);
        }
        return boxUnaligned;
    }

    private Capacity<TimetablePeriod> getIntersectedCapacity(
            Function<TessellationBox<TimetablePeriod>, Capacity<TimetablePeriod>> capacityExtractor) {
        if (intersectingBoxes.isEmpty()) return new PeriodCapacity(new HashSet<>());
        ArrayList<TessellationBox<TimetablePeriod>> lessonCycleBoxes = new ArrayList<>(intersectingBoxes);
        TessellationBox<TimetablePeriod> firstLessonCycleBox = lessonCycleBoxes.get(0);
        PeriodCapacity intersectedCapacity = new PeriodCapacity(capacityExtractor.apply(firstLessonCycleBox).getShape());

        for (int nextCycleBoxIndex = 1; nextCycleBoxIndex < lessonCycleBoxes.size(); nextCycleBoxIndex++) {
            TessellationBox<TimetablePeriod> nextLessonCycleBox = lessonCycleBoxes.get(nextCycleBoxIndex);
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
        return getIntersectedCapacity(TessellationBox::getTotalCapacity);

    }

    @Override
    public Capacity<TimetablePeriod> getOccupied() {
        return getIntersectedCapacity(TessellationBox::getOccupied);
    }

    @Override
    public Capacity<TimetablePeriod> getResidual() {
        return getIntersectedCapacity(TessellationBox::getResidual);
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
            for (TessellationBox<TimetablePeriod> pLessonCycleBox : intersectingBoxes) {
                alteration = pLessonCycleBox.add(lessonCycle) || alteration;
            }
        }
        if (alteration) intersectedCycles.add(iCanTessellate);
        return alteration;
    }

    @Override
    public boolean remove(CanTessellate<TimetablePeriod> iCanTessellate) {
        boolean alteration = false;
        LessonCycle lessonCycle = (LessonCycle) iCanTessellate;
            for (TessellationBox<TimetablePeriod> pLessonCycleBox : intersectingBoxes) {
                alteration = alteration || pLessonCycleBox.remove(lessonCycle);
            }
            if (alteration) intersectedCycles.remove(iCanTessellate);
        return alteration;
    }

    @Override
    public Set<CanTessellate<TimetablePeriod>> getContents() {
        return intersectingBoxes.stream()
                .map(TessellationBox::getContents)
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
    }

    @Override
    public List<CanTessellate<TimetablePeriod>> getOwnersOf(TimetablePeriod tessellationUnit) {
        return intersectingBoxes.stream()
                .filter(tBox -> !tBox.getOwnersOf(tessellationUnit).isEmpty())
                .map(tBox -> tBox.getOwnersOf(tessellationUnit))
                .flatMap(Collection::stream)
                .toList();

    }

    @Override
    public int compareTo(@NotNull TessellationBox<TimetablePeriod> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getResidual().getSize() - otherTessellationBox.getResidual().getSize();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }


}
