package com.futuredyme.Scheduling.Boxes;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.Observer;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;

import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Entities.Closures.CircularHierarchyException;
import com.futuredyme.Entities.Party.Organization.Organization;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;


public class NoOverlapDomainBox extends AbstractBox<WorkProjectSeriesFactory, CycleWorkerGrouping> implements TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    protected final Set<NoOverlapDomainBox> childBoxes = new HashSet<>();
    protected final Map<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>, Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>>> workerToDomainSetMap = new HashMap<>();
    protected final Map<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>, CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerToTaskAssignmentMap = new HashMap<>();
    protected final Set<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> cyclesAtThisLevel = new HashSet<>();
    protected Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> unAssignedWorkerCache =null;
    protected Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomains;
    protected List<Observer> observers = new ArrayList<>();
    protected Set<NoOverlapDomainBox> parentBoxes = new HashSet<>();
    protected Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> domainsWithAvailabilityCache;
    protected Organization owner;

    public NoOverlapDomainBox(Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomains) {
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

    public Set<NoOverlapDomainBox> getChildBoxes() {
        return childBoxes;
    }

    public void propagateNotifyDownwards() {
        notifyThisLevel();
        if (!childBoxes.isEmpty()) childBoxes.forEach(NoOverlapDomainBox::propagateNotifyDownwards);
    }

    /** Returns: true to indicate any change in state.
     * False == boxes were already aligned.
     * */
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

    public boolean unRegisterChild(TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> boxToUnAlign) {
        boolean process = childBoxes.remove(boxToUnAlign);
        if (process) {
            boxToUnAlign.clearParents();
        }
        return process;
    }

    public Organization getOwner() {
        return owner;
    }

    public void setOwner(Organization party) {
        this.owner = party;
    }

    @Override
    public boolean assignWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> occupier) {
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> units = workerGrouping.getWorkers();
        boolean modification = false;
        if (occupier == null) {
            for (Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> unit : units) {
                boolean nextModification = workerToTaskAssignmentMap.remove(unit) != null;
                modification = modification || nextModification;
            }
        } else {
            HashSet<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerHashSet = new HashSet<>(workerToDomainSetMap.keySet());
            workerHashSet.removeAll(this.getMappedWorkersIncludingChildren());
            if (workerHashSet.containsAll(units)) {
                for (Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> timetablePeriod : units) {
                    boolean nextModification = workerToTaskAssignmentMap.put(timetablePeriod, occupier) != occupier;
                    modification = modification || nextModification;
                }
            }
        }

        if (modification) {
            voidCaches();
            updateScarcityFactors(workerGrouping);
        }

        return modification;
    }

    private void voidCaches() {
        domainsWithAvailabilityCache = null;
        unAssignedWorkerCache = null;
    }

    @Override
    public boolean contains(CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> iCanTessellate) {
        Set<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> contents = getContents();
        return contents.contains(iCanTessellate);
    }

    @Override
    public boolean excludes(CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> iCanTessellate) {

        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> occupied = new HashSet<>(getMappedWorkersIncludingChildren());
        occupied.addAll(getMappedWorkersIncludingParents());
        List<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> overlappingWorkers = iCanTessellate.getShape().stream()
                .filter(occupied::contains)
                .toList();
        return !overlappingWorkers.isEmpty();

    }

    @Override
    public boolean add(CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> canTessellate) {
        if (excludes(canTessellate)) return false;
        cyclesAtThisLevel.add(canTessellate);
        canTessellate.getShape().forEach(worker -> workerToTaskAssignmentMap.putIfAbsent(worker, canTessellate));
        notifyFullStack();
        return true;
    }

    @Override
    public boolean remove(CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> iCanTessellate) {
        boolean removed = cyclesAtThisLevel.remove(iCanTessellate);
        if (removed) {
            iCanTessellate.getShape().forEach(workerToTaskAssignmentMap::remove);
            notifyFullStack();
        }
        return removed;
    }

    @Override
    public @NotNull Set<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> getContents() {
        return Collections.unmodifiableSet(cyclesAtThisLevel);
    }

    @Override @NotNull
    public Set<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> getContentsIncludingChildren() {
        Set<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> allContentsIncludingChildren = cyclesAtThisLevel.isEmpty() ?
                new HashSet<>() : new HashSet<>(cyclesAtThisLevel);
        if (!childBoxes.isEmpty()) childBoxes.stream()
                .map(TessellationBox::getContentsIncludingChildren)
                .forEach(allContentsIncludingChildren::addAll);
        return allContentsIncludingChildren;
    }

    @Override
    public @NotNull Set<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> getContentsIncludingParents() {
        Set<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> contents = new HashSet<>(this.getContents());
        if (!this.parentBoxes.isEmpty()) contents.addAll(getAllParents().stream().map(NoOverlapDomainBox::getContents).flatMap(Set::stream).toList());
        return contents;
    }

    @Override
    public CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> getEmployerOf(Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryWorker) {
        CanTessellate<WorkProjectSeriesFactory,CycleWorkerGrouping> employer = null;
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
    public Set<WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>> getWorkerGroupings() {
        return getDomains().stream().flatMap(aDomain -> aDomain.getAllSubDomains().stream()).collect(Collectors.toSet());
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
        return workerGrouping.getWorkers().stream().map(workerToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
    }

    @Override
    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> getDomainsWithAvailability() {
        if (domainsWithAvailabilityCache == null) {
            HashSet<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> domainsAvailableHashSet = new HashSet<>();
            HashSet<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> domainsHashSetUnchecked = new HashSet<>(this.workerDomains);
            Deque<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> unmappedWorkerDeque = new ArrayDeque<>(getUnAssignedWorkersFullHierarchy());
            while (!domainsHashSetUnchecked.isEmpty() && !unmappedWorkerDeque.isEmpty()) {
                Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> nextAvailableWorker = unmappedWorkerDeque.poll();
                Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomainSet = workerToDomainSetMap.get(nextAvailableWorker);
                domainsAvailableHashSet.addAll(workerDomainSet);
                domainsHashSetUnchecked.removeAll(workerDomainSet);
            }
            domainsWithAvailabilityCache = domainsAvailableHashSet;
        }
        return domainsWithAvailabilityCache;
    }

    @Override
    public Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getMappedWorkersIncludingParents() {
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> mappedUnits = getMappedUnitsThisLevel();
        if (parentBoxes != null) {
            mappedUnits.addAll(getAllParents().stream().map(NoOverlapDomainBox::getMappedUnitsThisLevel).flatMap(Set::stream).collect(Collectors.toSet()));
        }
        return mappedUnits;
    }

    @Override
    public Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getMappedWorkersIncludingChildren() {
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> timetablePeriods = workerToTaskAssignmentMap.isEmpty() ?
                new HashSet<>() : new HashSet<>(workerToTaskAssignmentMap.keySet());
        if (!childBoxes.isEmpty()) {
            childBoxes.stream()
                    .map(TessellationBox::getMappedWorkersIncludingChildren)
                    .forEach(timetablePeriods::addAll);
        }
        return timetablePeriods;
    }

    @Override
    public Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnMappedWorkersThisLevel() {
        HashSet<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> timetablePeriods = new HashSet<>(workerToDomainSetMap.keySet());
        timetablePeriods.removeAll(workerToTaskAssignmentMap.keySet());
        return timetablePeriods;
    }

    @Override
    public Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnAssignedWorkersFullHierarchy() {
        if (unAssignedWorkerCache == null) {
            Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> unMappedUnitsFullHierarchy = new HashSet<>(getUnMappedWorkersThisLevel());
            unMappedUnitsFullHierarchy.removeAll(getMappedWorkersIncludingParents());
            unMappedUnitsFullHierarchy.removeAll(getMappedWorkersIncludingChildren());
            unAssignedWorkerCache = unMappedUnitsFullHierarchy;
        }
        return unAssignedWorkerCache;
    }

    @Override
    public int getDegreeOfNesting() {
        if (parentBoxes.isEmpty()) return 0;
        else return this.parentBoxes.stream().map(NoOverlapDomainBox::getDegreeOfNesting).reduce(Math::max).orElse(0) + 1;
    }

    private void updateScarcityFactors(WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping) {
        Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomainSet = workerGrouping.getWorkers().stream().map(workerToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> unMappedWorkersFullHierarchy = getUnAssignedWorkersFullHierarchy();
        for (WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryWorkerDomain : workerDomainSet) {
            HashSet<WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerGroupings = new HashSet<>(cycleFactoryWorkerDomain.getAllSubDomains());
            Set<WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>> groupingToRemove = new HashSet<>();
            for (WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> grouping : workerGroupings) {
                Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> workers = grouping.getWorkers();
                boolean keep = true;
                for (Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> worker : workers) {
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
            int finalFactor = Double.isInfinite(updatedFactor) ? Integer.MAX_VALUE : Math.toIntExact(Math.round(updatedFactor));
            for (WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> grouping : workerGroupings) {
                grouping.setScarcityFactor(finalFactor);
            }
        }
    }

    @NotNull
    public HashSet<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getMappedUnitsThisLevel() {
        return workerToTaskAssignmentMap.isEmpty() ? new HashSet<>() : new HashSet<>(workerToTaskAssignmentMap.keySet());
    }

    public Set<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> getCompletedCanTessellatesIncludingParents() {
        HashSet<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> canTessellates = new HashSet<>(getCompletedCanTessellates());
        if (!parentBoxes.isEmpty()) {
            canTessellates.addAll(
                    getAllParents()
                            .stream()
                            .map(NoOverlapDomainBox::getCompletedCanTessellates)
                            .flatMap(Set::stream)
                            .toList()
            );
        }
        return canTessellates;
    }

    public Set<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> getCompletedCanTessellates() {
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

    @Override
    public int compareTo(@NotNull TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getUnAssignedWorkersFullHierarchy().size() - otherTessellationBox.getUnAssignedWorkersFullHierarchy().size();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }
}
