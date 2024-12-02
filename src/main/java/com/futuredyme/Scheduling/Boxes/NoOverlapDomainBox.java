package com.futuredyme.Scheduling.Boxes;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.Observer;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Entities.Closures.CircularHierarchyException;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;


public class NoOverlapDomainBox extends AbstractBox<WorkProjectSeriesFactory, CycleWorkerGrouping> implements TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    @Getter
    private final Set<NoOverlapDomainBox> childBoxes = new HashSet<>();
    private final Set<NoOverlapDomainBox> parentBoxes = new HashSet<>();
    protected final Map<Integer, Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>>> workerToDomainSetMap = new HashMap<>();

    /**
     * All workers begin set to TRUE and are flipped to FALSE when assigned.
     * */
    protected final BitSet availableWorkers = new BitSet();
    protected BitSet availableWorkerCache = null;
    protected Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomains;
    protected List<Observer> observers = new ArrayList<>();
    protected Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> domainsWithAvailabilityCache;

    public NoOverlapDomainBox(Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomains) {
        super();
        this.workerDomains = workerDomains;
        performUnitToDomainMapping();
    }

    private void performUnitToDomainMapping() {
        workerDomains.forEach(domain ->
                domain.workersInThisDomain().forEach(worker ->
                {
                    availableWorkers.set(worker.getIndex());
                    workerToDomainSetMap.computeIfAbsent(worker.getIndex(), k -> new HashSet<>()).add(domain);
                })
        );
    }

    public void propagateNotifyDownwards() {
        notifyThisLevel();
        if (!childBoxes.isEmpty()) childBoxes.forEach(NoOverlapDomainBox::propagateNotifyDownwards);
    }

    /**
     * Returns: true to indicate any change in state.
     * False == boxes were already aligned.
     */
    public boolean registerChild(NoOverlapDomainBox childBoxToRegister) {
        if (childBoxToRegister.getParents().contains(this)) return false;
        boolean boxAligned = childBoxToRegister.addParent(this);
        if (boxAligned) {
            childBoxes.add(childBoxToRegister);
        }
        return boxAligned;
    }

    public Set<NoOverlapDomainBox> getParents() {
        return this.parentBoxes;
    }

    public boolean addParent(@NotNull NoOverlapDomainBox parentNoOverlapDomainBox) {
        if (!this.parentBoxes.isEmpty()) {
            boolean circularHierarchy = parentNoOverlapDomainBox.getAllParents().stream().anyMatch(noOverlapDomainBox -> noOverlapDomainBox.getParents().contains(this));// Looks suspicious, but we need to remove the additional SingleLayerCycleBox and make all nodes the same class.
            if (circularHierarchy) {
                throw new CircularHierarchyException(String.format("Circular hierarchy detected between {%s} and {%s}", this, parentNoOverlapDomainBox));
            }
        }
        return parentBoxes.add(parentNoOverlapDomainBox);

    }

    public Set<NoOverlapDomainBox> getAllParents() {
        Set<NoOverlapDomainBox> noOverlapDomainBoxes = new HashSet<>(getParents());
        getParents().stream().map(NoOverlapDomainBox::getParents).forEach(noOverlapDomainBoxes::addAll);
        return noOverlapDomainBoxes;
    }

    public boolean unRegisterChild(NoOverlapDomainBox boxToUnAlign) {
        boolean process = childBoxes.remove(boxToUnAlign);
        if (process) {
            boxToUnAlign.parentBoxes.remove(this);
        }
        return process;
    }

    public void unassignWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping) {
        Set<? extends Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> units = workerGrouping.getWorkers();
        for (Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> unit : units) {
            unassignWorker(unit);
        }
        voidCaches(); // 28/11/24 The unassigned work cache seemed out of sync. Did we need to void it?
    }

    private void unassignWorker(Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> unit) {
        availableWorkers.set(unit.getIndex(), true);
    }

    @Override
    public boolean assignWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping) {
        BitSet workerBitSet = workerGrouping.getWorkerBitSet();
        BitSet availableWorkersFullHierarchy = this.getAvailableWorkersFullHierarchy();
        availableWorkersFullHierarchy.and(workerBitSet);
        if (availableWorkersFullHierarchy.equals(workerBitSet)) {
            availableWorkers.andNot(workerBitSet);
        } else {
            throw new IllegalArgumentException("Attempting to assign workers that are unavailable");
        }

        voidCaches();
        updateScarcityFactors(workerGrouping);
        return true;
    }

    private void voidCaches() {
        domainsWithAvailabilityCache = null;
        availableWorkerCache = null;
    }

    /**
     * Returns TRUE if any of the Workers' indices are set as FALSE in the availableWorkers BitSet.
     * */
    @Override
    public boolean excludes(Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> iCanTessellate) {
        return iCanTessellate.stream().allMatch(w -> availableWorkers.get(w.getIndex()));
    }

    @Override
    public boolean add(Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> canTessellate) {
        if (excludes(canTessellate)) return false;

        for (Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> worker : canTessellate) {
            assignWorker(worker);
        }
        notifyFullStack();
        return true;
    }

    private void assignWorker(Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> worker) {
        availableWorkers.set(worker.getIndex(), false);
    }

    /**
     * Unassigns all workers in the set (i.e. sets their bits to true).
     * */
    @Override
    public boolean unassignSet(Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> iCanTessellate) {
        iCanTessellate.forEach(w -> availableWorkers.set(w.getIndex(), true));
        notifyFullStack();
        return true;
    }

    @Override
    public void clearParents() {
        this.parentBoxes.clear();
    }

    @Override
    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> getDomains() {
        return Collections.unmodifiableSet(workerDomains);
    }

    @Override
    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> getDomains(WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping) {
        return workerGrouping.getWorkerBitSet().stream().boxed().map(workerToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
    }

    @Override
    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> getDomainsWithAvailability() {
        if (domainsWithAvailabilityCache == null) {
            HashSet<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> domainsAvailableHashSet = new HashSet<>();
            HashSet<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> domainsHashSetUnchecked = new HashSet<>(this.workerDomains);
            BitSet availableWorkersFullHierarchy = getAvailableWorkersFullHierarchy();

            for (int i = availableWorkersFullHierarchy.nextSetBit(0); i >= 0; i = availableWorkersFullHierarchy.nextSetBit(i+1)) {     // operate on index i here
                Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomainSet = workerToDomainSetMap.get(i);
                domainsAvailableHashSet.addAll(workerDomainSet);
                domainsHashSetUnchecked.removeAll(workerDomainSet);
                if (i == Integer. MAX_VALUE || domainsHashSetUnchecked.isEmpty()) {
                      break; // or (i+1) would overflow
                  }
            }
            domainsWithAvailabilityCache = domainsAvailableHashSet;
        }
        return domainsWithAvailabilityCache;
    }


    private BitSet getAvailableWorkersIncludingParents() {
        BitSet availableWorkersThisLevel = (BitSet) availableWorkers.clone();
            parentBoxes.stream()
                    .map(NoOverlapDomainBox::getAvailableWorkersIncludingParents)
                    .forEach(availableWorkersThisLevel::and);
        return availableWorkersThisLevel;
    }

    /**
     * Combines the BitSets of children Boxes via AND,
     * returning only the Bits that are true (available) across all descendants' boxes.
     * */
    private BitSet getAvailableWorkersIncludingChildren() {
        BitSet responseBitSet = (BitSet) availableWorkers.clone();
        if (!childBoxes.isEmpty()) {
            childBoxes.stream()
                    .map(NoOverlapDomainBox::getAvailableWorkersIncludingChildren)
                    .forEach(responseBitSet::and);
        }
        return responseBitSet;
    }


    /**
     * Returns a new BitSet combining the BitSets of all children and parents via AND.
     * */
    @Override
    public BitSet getAvailableWorkersFullHierarchy() {
        if (availableWorkerCache == null) {
            BitSet availableWorkersIncludingChildren = getAvailableWorkersIncludingChildren();
            availableWorkersIncludingChildren.and(getAvailableWorkersIncludingParents());
            availableWorkerCache = availableWorkersIncludingChildren;
        }
        return availableWorkerCache;
    }

    @Override
    public int getDegreeOfNesting() {
        if (parentBoxes.isEmpty()) return 0;
        else
            return this.parentBoxes.stream().map(NoOverlapDomainBox::getDegreeOfNesting).reduce(Math::max).orElse(0) + 1;
    }

    private void updateScarcityFactors(WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping) {
        Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomainSet = workerGrouping.getWorkerBitSet().stream().boxed().map(workerToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
        BitSet unMappedWorkersFullHierarchy = getAvailableWorkersFullHierarchy();
        for (WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryWorkerDomain : workerDomainSet) {
            HashSet<WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerGroupings = new HashSet<>(cycleFactoryWorkerDomain.getAllSubDomains());
            Set<WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>> groupingToRemove = new HashSet<>();
            for (WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> grouping : workerGroupings) {
                Set<? extends Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> workers = grouping.getWorkers();
                boolean keep = true;
                for (Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> worker : workers) {
                    keep = keep && unMappedWorkersFullHierarchy.get(worker.getIndex());
                }
                if (!keep)
                    groupingToRemove.add(grouping);
            }
            workerGroupings.removeAll(groupingToRemove);
            int startingSize = cycleFactoryWorkerDomain.getAllSubDomains().size();
            double updatedFactor = Double.POSITIVE_INFINITY;
            if (!workerGroupings.isEmpty()) {
                updatedFactor = (1D / ((double) workerGroupings.size() / startingSize));
                for (int i = 0; i < 3; i++) {
                    updatedFactor *= updatedFactor;
                }

            }
            for (WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> grouping : workerGroupings) {
                grouping.setScarcityFactor(updatedFactor);
            }
        }
    }

    @Override
    public void addObserver(Observer o) {
        observers.add(o);
    }

    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyFullStack() {
        notifyThisLevel();
        propagateNotifyUpwards();
        if (!childBoxes.isEmpty()) childBoxes.forEach(NoOverlapDomainBox::propagateNotifyDownwards);
    }

    protected void notifyThisLevel() {
        voidCaches();
        for (Observer o :
                observers) {
            o.update();
        }
    }

    protected void propagateNotifyUpwards() {
        if (!parentBoxes.isEmpty()) {
            getAllParents().forEach(NoOverlapDomainBox::notifyThisLevel);
        }
    }

    private Set<NoOverlapDomainBox> getDescendants() {
        HashSet<NoOverlapDomainBox> noOverlapDomainBoxes = new HashSet<>(childBoxes);
        childBoxes.stream().map(NoOverlapDomainBox::getDescendants).forEach(noOverlapDomainBoxes::addAll);
        return noOverlapDomainBoxes;
    }

    private Set<NoOverlapDomainBox> getAncestors() {
        HashSet<NoOverlapDomainBox> noOverlapDomainBoxes = new HashSet<>(parentBoxes);
        parentBoxes.stream().map(NoOverlapDomainBox::getAncestors).forEach(noOverlapDomainBoxes::addAll);
        return noOverlapDomainBoxes;
    }

    /**
     * TODO: Not sure this method is serving actually any purpose currently, as the task batch queue doesn't look like it uses a box-based sort - it defers to the owner.
     * */
    @Override
    public int compareTo(@NotNull TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        if (otherTessellationBox instanceof NoOverlapDomainBox relation) {
            if (getDescendants().contains(relation)) {
                return -1;
            } else if (getAncestors().contains(relation)) {
                return 1;
            }
        }
        int capacityComparison = this.getAvailableWorkersFullHierarchy().size() - otherTessellationBox.getAvailableWorkersFullHierarchy().size();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }

    public boolean areAllAvailable(WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping) {
        BitSet availableWorkersFullHierarchy = getAvailableWorkersFullHierarchy();
        availableWorkersFullHierarchy.and(workerGrouping.getWorkerBitSet());
        return availableWorkersFullHierarchy.equals(workerGrouping.getWorkerBitSet());
    }
}
