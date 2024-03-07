package com.futuredyme.Data.Domain.EducationScheduling.Boxes;

import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Data.Generic.MetaData.CircularHierarchyException;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Roles.PartyRole;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.Tessellation.Observer;
import com.futuredyme.Algorithms.Tessellation.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Controls the allocation availability of cycles.
 * Examples: FormGroupBox (unless students are exactly aligned in their attendance), YearGroupCycleBox <br/>
 * <b>Needs an observer pattern method to ring fence allocations that aren't urgent but are constrained.</b>
 */
public abstract class AbstractCycleBox extends AbstractBox<CycleFactory, CycleWorkerGrouping> {

    protected final Map<Worker<CycleFactory, CycleWorkerGrouping>, Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>>> workerToDomainSetMap = new HashMap<>();
    protected final Map<Worker<CycleFactory, CycleWorkerGrouping>, CanTessellate<CycleFactory, CycleWorkerGrouping>> workerToOccupierMap = new HashMap<>();
    protected Set<Worker<CycleFactory, CycleWorkerGrouping>> unMappedWorkersCache =null;
    protected final Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> cyclesAtThisLevel = new HashSet<>();
    protected Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> workerDomains;
    protected List<Observer> observers = new ArrayList<>();
    protected Set<MultiLayerCycleBox> parentBoxes = new HashSet<>();
    protected Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> domainsWithAvailabilityCache;

    public Party getOwner() {
        return owner;
    }

    protected Party owner;


    public AbstractCycleBox(@NotNull Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> workerDomains) {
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

    @Override
    public boolean assignWorkerGrouping(@NotNull WorkerGrouping<CycleFactory, CycleWorkerGrouping> workerGrouping, CanTessellate<CycleFactory, CycleWorkerGrouping> occupier) {
        Set<Worker<CycleFactory, CycleWorkerGrouping>> units = workerGrouping.getWorkers();
        boolean modification = false;
        if (occupier == null) {
            for (Worker<CycleFactory, CycleWorkerGrouping> unit : units) {
                boolean nextModification = workerToOccupierMap.remove(unit) != null;
                modification = modification || nextModification;
            }
        } else {
            HashSet<Worker<CycleFactory, CycleWorkerGrouping>> timetablePeriods = new HashSet<>(workerToDomainSetMap.keySet());
            timetablePeriods.removeAll(this.getMappedWorkersIncludingChildren());
            if (timetablePeriods.containsAll(units)) {
                for (Worker<CycleFactory, CycleWorkerGrouping> timetablePeriod : units) {
                    boolean nextModification = workerToOccupierMap.put(timetablePeriod, occupier) != occupier;
                    modification = modification || nextModification;
                }
            }
        }

        if (modification) {
            domainsWithAvailabilityCache = null;
            unMappedWorkersCache = null;
            updateScarcityFactors(workerGrouping);
        }

        return modification;
    }

    private void updateScarcityFactors(WorkerGrouping<CycleFactory, CycleWorkerGrouping> workerGrouping) {
        Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> workerDomainSet = workerGrouping.getWorkers().stream().map(workerToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
        Set<Worker<CycleFactory, CycleWorkerGrouping>> unMappedWorkersFullHierarchy = getUnMappedWorkersFullHierarchy();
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

    @Override
    public boolean contains(CanTessellate<CycleFactory, CycleWorkerGrouping> iCanTessellate) {
        return cyclesAtThisLevel.contains(iCanTessellate);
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
        canTessellate.getShape().forEach(worker -> workerToOccupierMap.putIfAbsent(worker, canTessellate));
        return true;
    }

    public Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> getCompletedCanTessellates() {
        return workerToOccupierMap.values().stream().filter(CanTessellate::getCompletedStatus).collect(Collectors.toSet());
    }

    public Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> getCompletedCanTessellatesIncludingParents() {
        HashSet<CanTessellate<CycleFactory, CycleWorkerGrouping>> canTessellates = new HashSet<>(getCompletedCanTessellates());
        if (!parentBoxes.isEmpty()) {
            canTessellates.addAll(
                    getAllParents()
                            .stream()
                            .map(MultiLayerCycleBox::getCompletedCanTessellates)
                            .flatMap(Set::stream)
                            .toList()
            );
        }
        return canTessellates;
    }

    @Override
    public boolean remove(CanTessellate<CycleFactory, CycleWorkerGrouping> iCanTessellate) {
        return cyclesAtThisLevel.remove(iCanTessellate);
    }

    @Override
    public @NotNull Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> getContents() {
        return Collections.unmodifiableSet(cyclesAtThisLevel);
    }

    @Override
    public @NotNull Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> getContentsIncludingParents() {
        Set<CanTessellate<CycleFactory, CycleWorkerGrouping>> contents = new HashSet<>(this.getContents());
        if (!this.parentBoxes.isEmpty()) contents.addAll(getAllParents().stream().map(MultiLayerCycleBox::getContents).flatMap(Set::stream).toList());
        return contents;
    }

    @Override
    public CanTessellate<CycleFactory, CycleWorkerGrouping> getEmployerOf(Worker<CycleFactory, CycleWorkerGrouping> cycleFactoryWorker) {
        if (workerToOccupierMap.containsKey(cycleFactoryWorker)) {
            return workerToOccupierMap.get(cycleFactoryWorker);
        } else if (!parentBoxes.isEmpty()) {
            return getAllParents()
                    .stream()
                    .filter(multiLayerCycleBox -> multiLayerCycleBox.getMappedUnitsThisLevel().contains(cycleFactoryWorker))
                    .findFirst()
                    .map(multiLayerCycleBox -> multiLayerCycleBox.getEmployerOf(cycleFactoryWorker))
                    .orElse(null);

        }
        return null;
    }

    @Override
    @NotNull
    public Set<WorkerGrouping<CycleFactory, CycleWorkerGrouping>> getWorkerGroupings() {
        return getDomains().stream().flatMap(aDomain -> aDomain.getAllSubDomains().stream()).collect(Collectors.toSet());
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
            Deque<Worker<CycleFactory, CycleWorkerGrouping>> unmappedWorkerDeque = new ArrayDeque<>(getUnMappedWorkersFullHierarchy());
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
            mappedUnits.addAll(getAllParents().stream().map(MultiLayerCycleBox::getMappedUnitsThisLevel).flatMap(Set::stream).collect(Collectors.toSet()));
        }
        return mappedUnits;
    }

    @NotNull
    public HashSet<Worker<CycleFactory, CycleWorkerGrouping>> getMappedUnitsThisLevel() {
        return workerToOccupierMap.isEmpty() ? new HashSet<>() : new HashSet<>(workerToOccupierMap.keySet());
    }

    @Override
    public Set<Worker<CycleFactory, CycleWorkerGrouping>> getMappedWorkersIncludingChildren() {
        return workerToOccupierMap.keySet();
    }

    @Override
    public Set<Worker<CycleFactory, CycleWorkerGrouping>> getUnMappedWorkersThisLevel() {
        HashSet<Worker<CycleFactory, CycleWorkerGrouping>> timetablePeriods = new HashSet<>(workerToDomainSetMap.keySet());
        timetablePeriods.removeAll(workerToOccupierMap.keySet());
        return timetablePeriods;
    }

    @Override
    public Set<Worker<CycleFactory, CycleWorkerGrouping>> getUnMappedWorkersFullHierarchy() {
        if (unMappedWorkersCache == null) {
            Set<Worker<CycleFactory, CycleWorkerGrouping>> unMappedUnitsFullHierarchy = new HashSet<>(getUnMappedWorkersThisLevel());
            unMappedUnitsFullHierarchy.removeAll(getMappedWorkersIncludingParents());
            unMappedUnitsFullHierarchy.removeAll(getMappedWorkersIncludingChildren());
            unMappedWorkersCache = unMappedUnitsFullHierarchy;
        }
        return unMappedWorkersCache;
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
    }

    protected void notifyThisLevel() {
        this.unMappedWorkersCache = null;
        this.domainsWithAvailabilityCache = null;
        for (Observer o :
                observers) {
            o.update();
        }
    }

    protected void propagateNotifyUpwards() {
        if (!parentBoxes.isEmpty()) {
            getAllParents().forEach(MultiLayerCycleBox::notifyThisLevel);
        }
    }


    public boolean addParent(@NotNull MultiLayerCycleBox pMultiLayerCycleBox) {
        if (!this.parentBoxes.isEmpty()) {
            boolean circularHierarchy = pMultiLayerCycleBox.getAllParents().stream().anyMatch(multiLayerCycleBox -> multiLayerCycleBox.getParents().contains(this));// Looks suspicious, but we need to remove the additional SingleLayerCycleBox and make all nodes the same class.
            if (circularHierarchy) {
                throw new CircularHierarchyException(String.format("Circular hierarchy detected between {%s} and {%s}", this, pMultiLayerCycleBox));
            }
        }
        return parentBoxes.add(pMultiLayerCycleBox);

    }


    @Override
    public void clearParents() {
        this.parentBoxes.clear();
    }


    public Set<MultiLayerCycleBox> getParents() {
        return this.parentBoxes;
    }

    public Set<MultiLayerCycleBox> getAllParents() {
        Set<MultiLayerCycleBox> multiLayerCycleBoxes = new HashSet<>(getParents());
        getParents().stream().map(MultiLayerCycleBox::getParents).forEach(multiLayerCycleBoxes::addAll);
        return multiLayerCycleBoxes;
    }


    @Override
    public int compareTo(@NotNull TessellationBox<CycleFactory, CycleWorkerGrouping> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getUnMappedWorkersFullHierarchy().size() - otherTessellationBox.getUnMappedWorkersFullHierarchy().size();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }

    abstract protected void propagateNotifyDownwards();

    @Override
    public Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> getDomains() {
        return Collections.unmodifiableSet(workerDomains);
    }

    @Override
    public int getDegreeOfNesting() {
        if (parentBoxes.isEmpty()) return 0;
        else return this.parentBoxes.stream().map(MultiLayerCycleBox::getDegreeOfNesting).reduce(Math::max).orElse(0) + 1;
    }

    @Override
    public AbstractCycleBox setDescription(String description) {
        this.description = description;
        return this;
    }
}
