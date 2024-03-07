package com.futuredyme.Data.Domain.EducationScheduling.Boxes;

import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;

import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.Party;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Controls the allocation availability of cycles that synchronise attendance across individual CycleBox layers.
 * (This is the majority of LessonCycles.)
 * Examples: FormGroupBox (unless students are exactly aligned in their attendance), YearGroupCycleBox
 */
public class MultiLayerCycleBox extends AbstractCycleBox implements TessellationBox<CycleFactory, CycleWorkerGrouping> {


    public Set<AbstractCycleBox> getChildBoxes() {
        return childBoxes;
    }

    protected final Set<AbstractCycleBox> childBoxes = new HashSet<>();


    public MultiLayerCycleBox(Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> workerDomains) {
        super(workerDomains);
    }

    @Override
    public boolean contains(CanTessellate<CycleFactory, CycleWorkerGrouping> iCanTessellate) {
        Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> contents = getContents();
        return contents.contains(iCanTessellate);
    }

    @Override
    public @NotNull Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> getContents() {
        return Collections.unmodifiableSet(cyclesAtThisLevel);
    }

    @Override
    public Set<Worker<CycleFactory, CycleWorkerGrouping>> getMappedWorkersIncludingChildren() {
        Set<Worker<CycleFactory, CycleWorkerGrouping>> timetablePeriods = workerToOccupierMap.isEmpty() ?
                new HashSet<>() : new HashSet<>(workerToOccupierMap.keySet());
        if (!childBoxes.isEmpty()) {
            childBoxes.stream()
                    .map(TessellationBox::getMappedWorkersIncludingChildren)
                    .forEach(timetablePeriods::addAll);
        }
        return timetablePeriods;
    }

    @Override @NotNull
    public Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> getContentsIncludingChildren() {
        Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> allContentsIncludingChildren = cyclesAtThisLevel.isEmpty() ?
                new HashSet<>() : new HashSet<>(cyclesAtThisLevel);
        if (!childBoxes.isEmpty()) childBoxes.stream()
                .map(TessellationBox::getContentsIncludingChildren)
                .forEach(allContentsIncludingChildren::addAll);
        return allContentsIncludingChildren;
    }


    @Override
    public void notifyFullStack() {
        notifyThisLevel();
        propagateNotifyUpwards();
        if (!childBoxes.isEmpty()) childBoxes.forEach(AbstractCycleBox::propagateNotifyDownwards);
    }

    @Override
    public void propagateNotifyDownwards() {
        notifyThisLevel();
        if (!childBoxes.isEmpty()) childBoxes.forEach(AbstractCycleBox::propagateNotifyDownwards);
    }

    /** Returns: true to indicate any change in state.
     * False == boxes were already aligned.
     * */
    public boolean alignBox(AbstractCycleBox boxToAlign) {
        if (!boxToAlign.getParents().isEmpty() && (boxToAlign.getParents().contains(this))) return false;
        boolean boxAligned = boxToAlign.addParent(this);
        if (boxAligned) {
            childBoxes.add(boxToAlign);
        }
        return boxAligned;
    }
    public boolean unAlignBox(TessellationBox<CycleFactory, CycleWorkerGrouping> boxToUnAlign) {
        boolean process = childBoxes.remove(boxToUnAlign);
        if (process) {
            boxToUnAlign.clearParents();
        }
        return process;
    }

    public void setOwner(Party party) {
        this.owner = party;
    }
}
