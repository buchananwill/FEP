package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorkerGrouping;
import com.futuredyme.Data.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.Tessellation.CanTessellate;

import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Controls the allocation availability of cycles that synchronise attendance across individual CycleBox layers.
 * (This is the majority of LessonCycles.)
 * Examples: FormGroupBox (unless students are exactly aligned in their attendance), YearGroupCycleBox
 */
public class MultiLayerCycleBox extends AbstractCycleBox {


    public Set<AbstractCycleBox> getChildBoxes() {
        return childBoxes;
    }

    protected final Set<AbstractCycleBox> childBoxes = new HashSet<>();


    public MultiLayerCycleBox(Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomains) {
        super(workerDomains);
    }

    @Override
    public int countBoxIntersections() {
        return childBoxes.size();
    }

    @Override
    public boolean contains(CanTessellate<CycleFactory, CycleFactoryWorkerGrouping> iCanTessellate) {
        Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> contents = getContents();
        return contents.contains(iCanTessellate);
    }

    @Override
    public @NotNull Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> getContents() {
        return Collections.unmodifiableSet(cyclesAtThisLevel);
    }

    @Override
    public Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> getMappedWorkersIncludingChildren() {
        Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> timetablePeriods = workerToOccupierMap.isEmpty() ?
                new HashSet<>() : new HashSet<>(workerToOccupierMap.keySet());
        if (!childBoxes.isEmpty()) {
            childBoxes.stream()
                    .map(TessellationBox::getMappedWorkersIncludingChildren)
                    .forEach(timetablePeriods::addAll);
        }
        return timetablePeriods;
    }

    @Override @NotNull
    public Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> getContentsIncludingChildren() {
        Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> allContentsIncludingChildren = cyclesAtThisLevel.isEmpty() ?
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

    /** Returns: true to indicate any change in state.
     * False == boxes were already aligned.
     * */
    public boolean alignBox(AbstractCycleBox boxToAlign) {
        if (boxToAlign.getParent()!= null && this.equals(boxToAlign.getParent())) return false;
        boolean boxAligned = childBoxes.add(boxToAlign);
        if (boxAligned) {
            boxToAlign.setParent(this);
        }
        return boxAligned;
    }
    public boolean unAlignBox(TessellationBox<CycleFactory, CycleFactoryWorkerGrouping> boxToUnAlign) {
        boolean process = childBoxes.remove(boxToUnAlign);
        if (process) {
            boxToUnAlign.clearParent();
        }
        return process;
    }

}
