package com.futuredyme.EducationScheduling.Boxes;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.Observer;
import com.futuredyme.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;

import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Entities.Closures.CircularHierarchyException;
import com.futuredyme.Entities.Party.Party;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;


public class NoOverlapCycleBox extends AbstractBox<CycleFactory, CycleWorkerGrouping> implements TessellationBox<CycleFactory, CycleWorkerGrouping> {


    protected final Set<NoOverlapCycleBox> childBoxes = new HashSet<>();
    protected final Map<Worker<CycleFactory, CycleWorkerGrouping>, Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>>> workerToDomainSetMap = new HashMap<>();
    protected final Map<Worker<CycleFactory, CycleWorkerGrouping>, CanTessellate<CycleFactory, CycleWorkerGrouping>> workerToTaskAssignmentMap = new HashMap<>();
    protected final Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> cyclesAtThisLevel = new HashSet<>();
    protected Set<Worker<CycleFactory, CycleWorkerGrouping>> unAssignedWorkerCache =null;
    protected Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> workerDomains;
    protected List<Observer> observers = new ArrayList<>();
    protected Set<NoOverlapCycleBox> parentBoxes = new HashSet<>();
    protected Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> domainsWithAvailabilityCache;
    protected Party owner;

    public NoOverlapCycleBox(Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> workerDomains) {
        super();
        this.workerDomains = workerDomains;
        performUnitToDomainMapping();
    }

    private void performUnitToDomainMapping() {
        workerDomains.forEach(domain ->
                domain.workersInThisDomain().forEach(worker ->
                        workerToDomainSetMap.computeIfAbsent(worker, k -> new HashSet<>()).add(domain))
        );
    }

    public Set<NoOverlapCycleBox> getChildBoxes() {
        return childBoxes;
    }

    public void propagateNotifyDownwards() {
        notifyThisLevel();
        if (!childBoxes.isEmpty()) childBoxes.forEach(NoOverlapCycleBox::propagateNotifyDownwards);
    }

    /** Returns: true to indicate any change in state.
     * False == boxes were already aligned.
     * */
    public boolean alignBox(NoOverlapCycleBox boxToAlign) {
        if (!boxToAlign.getParents().isEmpty() && (boxToAlign.getParents().contains(this))) return false;
        boolean boxAligned = boxToAlign.addParent(this);
        if (boxAligned) {
            childBoxes.add(boxToAlign);
        }
        return boxAligned;
    }

    public Set<NoOverlapCycleBox> getParents() {
        return this.parentBoxes;
    }

    public boolean addParent(@NotNull NoOverlapCycleBox pNoOverlapCycleBox) {
        if (!this.parentBoxes.isEmpty()) {
            boolean circularHierarchy = pNoOverlapCycleBox.getAllParents().stream().anyMatch(multiLayerCycleBox -> multiLayerCycleBox.getParents().contains(this));// Looks suspicious, but we need to remove the additional SingleLayerCycleBox and make all nodes the same class.
            if (circularHierarchy) {
                throw new CircularHierarchyException(String.format("Circular hierarchy detected between {%s} and {%s}", this, pNoOverlapCycleBox));
            }
        }
        return parentBoxes.add(pNoOverlapCycleBox);

    }

    public Set<NoOverlapCycleBox> getAllParents() {
        Set<NoOverlapCycleBox> noOverlapCycleBoxes = new HashSet<>(getParents());
        getParents().stream().map(NoOverlapCycleBox::getParents).forEach(noOverlapCycleBoxes::addAll);
        return noOverlapCycleBoxes;
    }

    public boolean unAlignBox(TessellationBox<CycleFactory, CycleWorkerGrouping> boxToUnAlign) {
        boolean process = childBoxes.remove(boxToUnAlign);
        if (process) {
            boxToUnAlign.clearParents();
        }
        return process;
    }

    public Party getOwner() {
        return owner;
    }

    public void setOwner(Party party) {
        this.owner = party;
    }

    @Override
    public boolean assignWorkerGrouping(@NotNull WorkerGrouping<CycleFactory, CycleWorkerGrouping> workerGrouping, CanTessellate<CycleFactory, CycleWorkerGrouping> occupier) {
        Set<Worker<CycleFactory, CycleWorkerGrouping>> units = workerGrouping.getWorkers();
        boolean modification = false;
        if (occupier == null) {
            for (Worker<CycleFactory, CycleWorkerGrouping> unit : units) {
                boolean nextModification = workerToTaskAssignmentMap.remove(unit) != null;
                modification = modification || nextModification;
            }
        } else {
            HashSet<Worker<CycleFactory, CycleWorkerGrouping>> workerHashSet = new HashSet<>(workerToDomainSetMap.keySet());
            workerHashSet.removeAll(this.getMappedWorkersIncludingChildren());
            if (workerHashSet.containsAll(units)) {
                for (Worker<CycleFactory, CycleWorkerGrouping> timetablePeriod : units) {
                    boolean nextModification = workerToTaskAssignmentMap.put(timetablePeriod, occupier) != occupier;
                    modification = modification || nextModification;
                }
            }
        }

        if (modification) {
            domainsWithAvailabilityCache = null;
            unAssignedWorkerCache = null;
            updateScarcityFactors(workerGrouping);
        }

        return modification;
    }

    @Override
    public boolean contains(CanTessellate<CycleFactory, CycleWorkerGrouping> iCanTessellate) {
        Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> contents = getContents();
        return contents.contains(iCanTessellate);
    }

    @Override
    public boolean excludes(CanTessellate<CycleFactory, CycleWorkerGrouping> iCanTessellate) {

        Set<Worker<CycleFactory, CycleWorkerGrouping>> occupied = new HashSet<>(getMappedWorkersIncludingChildren());
        occupied.addAll(getMappedWorkersIncludingParents());
        List<Worker<CycleFactory, CycleWorkerGrouping>> overlappingWorkers = iCanTessellate.getShape().stream()
                .filter(occupied::contains)
                .toList();
        return !overlappingWorkers.isEmpty();

    }

    @Override
    public boolean add(CanTessellate<CycleFactory, CycleWorkerGrouping> canTessellate) {
        if (excludes(canTessellate)) return false;
        cyclesAtThisLevel.add(canTessellate);
        canTessellate.getShape().forEach(worker -> workerToTaskAssignmentMap.putIfAbsent(worker, canTessellate));
        return true;
    }

    @Override
    public boolean remove(CanTessellate<CycleFactory, CycleWorkerGrouping> iCanTessellate) {
        return cyclesAtThisLevel.remove(iCanTessellate);
    }

    @Override
    public @NotNull Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> getContents() {
        return Collections.unmodifiableSet(cyclesAtThisLevel);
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
    public @NotNull Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> getContentsIncludingParents() {
        Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> contents = new HashSet<>(this.getContents());
        if (!this.parentBoxes.isEmpty()) contents.addAll(getAllParents().stream().map(NoOverlapCycleBox::getContents).flatMap(Set::stream).toList());
        return contents;
    }

    @Override
    public CanTessellate<CycleFactory, CycleWorkerGrouping> getEmployerOf(Worker<CycleFactory, CycleWorkerGrouping> cycleFactoryWorker) {
        CanTessellate<CycleFactory,CycleWorkerGrouping> employer = null;
        if (workerToTaskAssignmentMap.containsKey(cycleFactoryWorker)) {
            employer = workerToTaskAssignmentMap.get(cycleFactoryWorker);
        }
        if (employer == null &&!parentBoxes.isEmpty()) {
            employer = getAllParents()
                    .stream()
                    .filter(multiLayerCycleBox -> multiLayerCycleBox.getMappedUnitsThisLevel().contains(cycleFactoryWorker))
                    .findFirst()
                    .map(multiLayerCycleBox -> multiLayerCycleBox.getEmployerOf(cycleFactoryWorker))
                    .orElse(null);
        }
        if (employer == null && !childBoxes.isEmpty()) {
            employer = getChildBoxes()
                    .stream()
                    .filter(noOverlapCycleBox -> noOverlapCycleBox.getMappedUnitsThisLevel().contains(cycleFactoryWorker))
                    .findFirst()
                    .map(multiLayerCycleBox -> multiLayerCycleBox.getEmployerOf(cycleFactoryWorker))
                    .orElse(null);
        }
        return employer;
    }

    @Override
    @NotNull
    public Set<WorkerGrouping<CycleFactory, CycleWorkerGrouping>> getWorkerGroupings() {
        return getDomains().stream().flatMap(aDomain -> aDomain.getAllSubDomains().stream()).collect(Collectors.toSet());
    }

    @Override
    public void clearParents() {
        this.parentBoxes.clear();
    }

    @Override
    public Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> getDomains() {
        return Collections.unmodifiableSet(workerDomains);
    }

    @Override
    public Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> getDomains(WorkerGrouping<CycleFactory, CycleWorkerGrouping> workerGrouping) {
        return workerGrouping.getWorkers().stream().map(workerToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
    }

    @Override
    public Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> getDomainsWithAvailability() {
        if (domainsWithAvailabilityCache == null) {
            HashSet<WorkerDomain<CycleFactory, CycleWorkerGrouping>> domainsAvailableHashSet = new HashSet<>();
            HashSet<WorkerDomain<CycleFactory, CycleWorkerGrouping>> domainsHashSetUnchecked = new HashSet<>(this.workerDomains);
            Deque<Worker<CycleFactory, CycleWorkerGrouping>> unmappedWorkerDeque = new ArrayDeque<>(getUnAssignedWorkersFullHierarchy());
            while (!domainsHashSetUnchecked.isEmpty() && !unmappedWorkerDeque.isEmpty()) {
                Worker<CycleFactory, CycleWorkerGrouping> nextAvailableWorker = unmappedWorkerDeque.poll();
                Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> workerDomainSet = workerToDomainSetMap.get(nextAvailableWorker);
                domainsAvailableHashSet.addAll(workerDomainSet);
                domainsHashSetUnchecked.removeAll(workerDomainSet);
            }
            domainsWithAvailabilityCache = domainsAvailableHashSet;
        }
        return domainsWithAvailabilityCache;
    }

    @Override
    public Set<Worker<CycleFactory, CycleWorkerGrouping>> getMappedWorkersIncludingParents() {
        Set<Worker<CycleFactory, CycleWorkerGrouping>> mappedUnits = getMappedUnitsThisLevel();
        if (parentBoxes != null) {
            mappedUnits.addAll(getAllParents().stream().map(NoOverlapCycleBox::getMappedUnitsThisLevel).flatMap(Set::stream).collect(Collectors.toSet()));
        }
        return mappedUnits;
    }

    @Override
    public Set<Worker<CycleFactory, CycleWorkerGrouping>> getMappedWorkersIncludingChildren() {
        Set<Worker<CycleFactory, CycleWorkerGrouping>> timetablePeriods = workerToTaskAssignmentMap.isEmpty() ?
                new HashSet<>() : new HashSet<>(workerToTaskAssignmentMap.keySet());
        if (!childBoxes.isEmpty()) {
            childBoxes.stream()
                    .map(TessellationBox::getMappedWorkersIncludingChildren)
                    .forEach(timetablePeriods::addAll);
        }
        return timetablePeriods;
    }

    @Override
    public Set<Worker<CycleFactory, CycleWorkerGrouping>> getUnMappedWorkersThisLevel() {
        HashSet<Worker<CycleFactory, CycleWorkerGrouping>> timetablePeriods = new HashSet<>(workerToDomainSetMap.keySet());
        timetablePeriods.removeAll(workerToTaskAssignmentMap.keySet());
        return timetablePeriods;
    }

    @Override
    public Set<Worker<CycleFactory, CycleWorkerGrouping>> getUnAssignedWorkersFullHierarchy() {
        if (unAssignedWorkerCache == null) {
            Set<Worker<CycleFactory, CycleWorkerGrouping>> unMappedUnitsFullHierarchy = new HashSet<>(getUnMappedWorkersThisLevel());
            unMappedUnitsFullHierarchy.removeAll(getMappedWorkersIncludingParents());
            unMappedUnitsFullHierarchy.removeAll(getMappedWorkersIncludingChildren());
            unAssignedWorkerCache = unMappedUnitsFullHierarchy;
        }
        return unAssignedWorkerCache;
    }

    @Override
    public int getDegreeOfNesting() {
        if (parentBoxes.isEmpty()) return 0;
        else return this.parentBoxes.stream().map(NoOverlapCycleBox::getDegreeOfNesting).reduce(Math::max).orElse(0) + 1;
    }

    private void updateScarcityFactors(WorkerGrouping<CycleFactory, CycleWorkerGrouping> workerGrouping) {
        Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> workerDomainSet = workerGrouping.getWorkers().stream().map(workerToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
        Set<Worker<CycleFactory, CycleWorkerGrouping>> unMappedWorkersFullHierarchy = getUnAssignedWorkersFullHierarchy();
        for (WorkerDomain<CycleFactory, CycleWorkerGrouping> cycleFactoryWorkerDomain : workerDomainSet) {
            HashSet<WorkerGrouping<CycleFactory, CycleWorkerGrouping>> workerGroupings = new HashSet<>(cycleFactoryWorkerDomain.getAllSubDomains());
            Set<WorkerGrouping<CycleFactory, CycleWorkerGrouping>> groupingToRemove = new HashSet<>();
            for (WorkerGrouping<CycleFactory, CycleWorkerGrouping> grouping : workerGroupings) {
                Set<Worker<CycleFactory, CycleWorkerGrouping>> workers = grouping.getWorkers();
                boolean keep = true;
                for (Worker<CycleFactory, CycleWorkerGrouping> worker : workers) {
                    keep = keep && unMappedWorkersFullHierarchy.contains(worker);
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
            for (WorkerGrouping<CycleFactory, CycleWorkerGrouping> grouping : workerGroupings) {
                grouping.setScarcityFactor(updatedFactor);
            }
        }
    }

    @NotNull
    public HashSet<Worker<CycleFactory, CycleWorkerGrouping>> getMappedUnitsThisLevel() {
        return workerToTaskAssignmentMap.isEmpty() ? new HashSet<>() : new HashSet<>(workerToTaskAssignmentMap.keySet());
    }

    public Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> getCompletedCanTessellatesIncludingParents() {
        HashSet<CanTessellate<CycleFactory, CycleWorkerGrouping>> canTessellates = new HashSet<>(getCompletedCanTessellates());
        if (!parentBoxes.isEmpty()) {
            canTessellates.addAll(
                    getAllParents()
                            .stream()
                            .map(NoOverlapCycleBox::getCompletedCanTessellates)
                            .flatMap(Set::stream)
                            .toList()
            );
        }
        return canTessellates;
    }

    public Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> getCompletedCanTessellates() {
        return workerToTaskAssignmentMap.values().stream().filter(CanTessellate::getCompletedStatus).collect(Collectors.toSet());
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
        if (!childBoxes.isEmpty()) childBoxes.forEach(NoOverlapCycleBox::propagateNotifyDownwards);
    }

    protected void notifyThisLevel() {
        this.unAssignedWorkerCache = null;
        this.domainsWithAvailabilityCache = null;
        for (Observer o :
                observers) {
            o.update();
        }
    }

    protected void propagateNotifyUpwards() {
        if (!parentBoxes.isEmpty()) {
            getAllParents().forEach(NoOverlapCycleBox::notifyThisLevel);
        }
    }

    @Override
    public int compareTo(@NotNull TessellationBox<CycleFactory, CycleWorkerGrouping> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getUnAssignedWorkersFullHierarchy().size() - otherTessellationBox.getUnAssignedWorkersFullHierarchy().size();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }
}
