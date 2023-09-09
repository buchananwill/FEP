package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.School.RaisePriorityAllocation;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Domain;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controls the allocation availability of cycles that synchronise attendance across individual CycleBox layers.
 * (This is the majority of LessonCycles.)
 * Examples: FormGroupBox (unless students are exactly aligned in their attendance), YearGroupCycleBox
 */
public class MultiLayerCycleBox<P extends Person> extends AbstractCycleBox<P> {


    protected final Set<AbstractCycleBox<P>> childBoxes = new HashSet<>();


    public MultiLayerCycleBox(Set<Domain<Worker<CycleFactory>>> domains, RaisePriorityAllocation<CycleFactory> raisePriorityAllocation) {
        super(domains, raisePriorityAllocation);
    }

    @Override
    public int countBoxIntersections() {
        return childBoxes.size();
    }

    @Override
    public boolean contains(CanTessellate<Worker<CycleFactory>> iCanTessellate) {
        Set<CanTessellate<Worker<CycleFactory>>> contents = getContents();
        return contents.contains(iCanTessellate);
    }

    @Override
    public @NotNull Set<CanTessellate<Worker<CycleFactory>>> getContents() {
        return Collections.unmodifiableSet(cyclesAtThisLevel);
    }

    @Override
    public Set<Worker<CycleFactory>> getMappedUnitsIncludingChildren() {
        Set<Worker<CycleFactory>> timetablePeriods = unitToOccupierMap.isEmpty() ?
                new HashSet<>() : new HashSet<>(unitToOccupierMap.keySet());
        if (!childBoxes.isEmpty()) {
            childBoxes.stream()
                    .map(TessellationBox::getMappedUnitsIncludingChildren)
                    .forEach(timetablePeriods::addAll);
        }
        return timetablePeriods;
    }

    @Override @NotNull
    public Set<CanTessellate<Worker<CycleFactory>>> getContentsIncludingChildren() {
        Set<CanTessellate<Worker<CycleFactory>>> allContentsIncludingChildren = cyclesAtThisLevel.isEmpty() ?
                new HashSet<>() : new HashSet<>(cyclesAtThisLevel);
        if (!childBoxes.isEmpty()) childBoxes.stream()
                .map(TessellationBox::getContentsIncludingChildren)
                .forEach(allContentsIncludingChildren::addAll);
        return allContentsIncludingChildren;
    }


    @Override
    public void notifyFullStack() {
        super.notifyFullStack();
        if (!childBoxes.isEmpty()) childBoxes.forEach(AbstractCycleBox::propagateNotifyDownwards);
    }

    @Override
    public void propagateNotifyDownwards() {
        notifyThisLevel();
        if (!childBoxes.isEmpty()) childBoxes.forEach(AbstractCycleBox::propagateNotifyDownwards);
    }

    @Override
    public Set<Domain<Worker<CycleFactory>>> getDomains() {
        Set<Domain<Worker<CycleFactory>>> domainSet = new HashSet<>();
        Set<Domain<Worker<CycleFactory>>> domainsFromLayers = childBoxes.stream()
                .map(TessellationBox::getDomains)
                .flatMap(Set::stream).collect(Collectors.toSet());
        if (this.domains!=null) domainSet.addAll(this.domains);
        domainSet.addAll(domainsFromLayers);
        return domainSet;
    }

    /** Returns: true to indicate any change in state.
     * False == boxes were already aligned.
     * */
    public boolean alignBox(AbstractCycleBox<P> boxToAlign) {
        if (boxToAlign.getParent()!= null && this.equals(boxToAlign.getParent())) return false;
        boolean boxAligned = childBoxes.add(boxToAlign);
        if (boxAligned) {
            boxToAlign.setParent(this);
        }
        return boxAligned;
    }
    public boolean unAlignBox(TessellationBox<Worker<CycleFactory>> boxToUnAlign) {
        boolean process = childBoxes.remove(boxToUnAlign);
        if (process) {
            boxToUnAlign.clearParent();
        }
        return process;
    }

}
