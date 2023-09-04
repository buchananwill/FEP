package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Capacity;
import com.futuredyme.Data.Tessellation.Domain;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Controls the allocation availability of cycles that synchronise attendance across individual CycleBox layers.
 * (This is the majority of LessonCycles.)
 * Examples: FormGroupBox (unless students are exactly aligned in their attendance), YearGroupCycleBox
 */
public class MultiLayerCycleBox<P extends Person> extends AbstractCycleBox<P> {


    protected final Set<CanTessellate<TimetablePeriod>> multiLayerCycles = new HashSet<>();
    protected final Set<TessellationBox<TimetablePeriod>> childBoxes = new HashSet<>();


    public MultiLayerCycleBox(Set<Domain<TimetablePeriod>> domains) {
        super(domains);
    }

    @Override
    public int countBoxIntersections() {
        return childBoxes.size();
    }

    @Override
    public Capacity<TimetablePeriod> getResidual() {
        if (checkResidualCache()) return residualCache;
        residualCache = getIntersectedCapacity(TessellationBox::getResidual);
        return residualCache;
    }

    @Override
    public boolean contains(CanTessellate<TimetablePeriod> iCanTessellate) {
        Set<CanTessellate<TimetablePeriod>> contents = getContents();
        return contents.contains(iCanTessellate);
    }

    @Override
    public Set<CanTessellate<TimetablePeriod>> getContents() {
        return childBoxes.stream()
                .map(TessellationBox::getContents)
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
    }

    @Override
    public Set<TimetablePeriod> getMappedUnitsIncludingChildren() {
        Set<TimetablePeriod> timetablePeriods = unitToOccupierMap.isEmpty() ?
                new HashSet<>() : new HashSet<>(unitToOccupierMap.keySet());
        if (!childBoxes.isEmpty()) {
            childBoxes.stream()
                    .map(TessellationBox::getMappedUnitsIncludingChildren)
                    .forEach(timetablePeriods::addAll);
        }
        return timetablePeriods;
    }

    @Override @NotNull
    public Set<CanTessellate<TimetablePeriod>> getContentsIncludingChildren() {
        Set<CanTessellate<TimetablePeriod>> allContentsIncludingChildren = multiLayerCycles.isEmpty() ?
                new HashSet<>() : new HashSet<>(multiLayerCycles);
        if (!childBoxes.isEmpty()) childBoxes.stream()
                .map(TessellationBox::getContentsIncludingChildren)
                .forEach(allContentsIncludingChildren::addAll);
        return allContentsIncludingChildren;
    }

    @Override
    public boolean add(CanTessellate<TimetablePeriod> iCanTessellate) {
      return multiLayerCycles.add(iCanTessellate);
    }

    @Override
    public boolean remove(CanTessellate<TimetablePeriod> iCanTessellate) {
        boolean alteration = false;
        LessonCycle lessonCycle = (LessonCycle) iCanTessellate;
        for (TessellationBox<TimetablePeriod> pLessonCycleBox : childBoxes) {
            alteration = alteration || pLessonCycleBox.remove(lessonCycle);
        }
        if (alteration) {
            multiLayerCycles.remove(iCanTessellate);
            residualCache = null;
        }
        return alteration;
    }

    @Override
    public List<CanTessellate<TimetablePeriod>> getOwnersOf(TimetablePeriod tessellationUnit) {
        return childBoxes.stream()
                .filter(tBox -> !tBox.getOwnersOf(tessellationUnit).isEmpty())
                .map(tBox -> tBox.getOwnersOf(tessellationUnit))
                .flatMap(Collection::stream)
                .toList();

    }

    @Override
    public void clearCache() {
        residualCache = null;
        childBoxes.forEach(TessellationBox::clearCache);
    }





    @Override
    public Set<Domain<TimetablePeriod>> getDomains() {
        Set<Domain<TimetablePeriod>> domainSet = new HashSet<>();
        Set<Domain<TimetablePeriod>> domainsFromLayers = childBoxes.stream()
                .map(TessellationBox::getDomains)
                .flatMap(Set::stream).collect(Collectors.toSet());
        if (this.domains!=null) domainSet.addAll(this.domains);
        domainSet.addAll(domainsFromLayers);
        return domainSet;
    }

    @Override
    public boolean checkResidualCache() {
        return residualCache != null && checkIntersectedCaches();
    }

    /** Returns: true to indicate any change in state.
     * False == boxes were already aligned.
     * */
    public boolean alignBox(TessellationBox<TimetablePeriod> boxToAlign) {
        if (boxToAlign.getParent()!= null && this.equals(boxToAlign.getParent())) return false;
        boolean boxAligned = childBoxes.add(boxToAlign);
        if (boxAligned) {
            boxToAlign.setParent(this);
        }
        return boxAligned;
    }
    public boolean unAlignBox(TessellationBox<TimetablePeriod> boxToUnAlign) {
        boolean process = childBoxes.remove(boxToUnAlign);
        if (process) {
            boxToUnAlign.clearParent();
        }
        return process;
    }

    public boolean checkIntersectedCaches() {
        return childBoxes.stream().allMatch(TessellationBox::checkResidualCache);
    }

    public Capacity<TimetablePeriod> projectIntersection(SingleLayerCycleBox<P> candidateBox) {
        Capacity<TimetablePeriod> candidateResidual = candidateBox.getResidual();
        Capacity<TimetablePeriod> residual = getResidual();
        return residual.getIntersectionOfCapacities(candidateResidual);
    }

    @Override
    public int compareTo(@NotNull TessellationBox<TimetablePeriod> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getResidual().getSize() - otherTessellationBox.getResidual().getSize();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }

    public Capacity<TimetablePeriod> getIntersectedCapacity(
            Function<TessellationBox<TimetablePeriod>, Capacity<TimetablePeriod>> capacityExtractor) {
        if (childBoxes.isEmpty()) return new PeriodCapacity(new HashSet<>());
        ArrayList<TessellationBox<TimetablePeriod>> lessonCycleBoxes = new ArrayList<>(childBoxes);
        TessellationBox<TimetablePeriod> firstLessonCycleBox = lessonCycleBoxes.get(0);
        PeriodCapacity intersectedCapacity = new PeriodCapacity(capacityExtractor.apply(firstLessonCycleBox).getShape());

        for (int nextCycleBoxIndex = 1; nextCycleBoxIndex < lessonCycleBoxes.size(); nextCycleBoxIndex++) {
            TessellationBox<TimetablePeriod> nextLessonCycleBox = lessonCycleBoxes.get(nextCycleBoxIndex);
            intersectedCapacity = (PeriodCapacity) intersectedCapacity.getIntersectionOfCapacities(capacityExtractor.apply(nextLessonCycleBox));
        }
        return intersectedCapacity;
    }

    @Override
    public Capacity<TimetablePeriod> getTotalCapacity() {
        return getIntersectedCapacity(TessellationBox::getTotalCapacity);

    }

    @Override
    public Capacity<TimetablePeriod> getOccupied() {
        return getIntersectedCapacity(TessellationBox::getOccupied);
    }
}
