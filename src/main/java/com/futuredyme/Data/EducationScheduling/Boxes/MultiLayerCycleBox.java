package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.School.RaisePriorityAllocation;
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


    protected final Set<TessellationBox<TimetablePeriod>> childBoxes = new HashSet<>();


    public MultiLayerCycleBox(Set<Domain<TimetablePeriod>> domains, RaisePriorityAllocation raisePriorityAllocation) {
        super(domains, raisePriorityAllocation);
    }

    @Override
    public int countBoxIntersections() {
        return childBoxes.size();
    }

    @Override
    public boolean contains(CanTessellate<TimetablePeriod> iCanTessellate) {
        Set<CanTessellate<TimetablePeriod>> contents = getContents();
        return contents.contains(iCanTessellate);
    }

    @Override
    public @NotNull Set<CanTessellate<TimetablePeriod>> getContents() {
        return Collections.unmodifiableSet(cyclesAtThisLevel);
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
        Set<CanTessellate<TimetablePeriod>> allContentsIncludingChildren = cyclesAtThisLevel.isEmpty() ?
                new HashSet<>() : new HashSet<>(cyclesAtThisLevel);
        if (!childBoxes.isEmpty()) childBoxes.stream()
                .map(TessellationBox::getContentsIncludingChildren)
                .forEach(allContentsIncludingChildren::addAll);
        return allContentsIncludingChildren;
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

}
