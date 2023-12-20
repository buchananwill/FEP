package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorkerGrouping;
import com.futuredyme.Data.EducationScheduling.School.ResourceMonitor;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Data.Tessellation.Observer;
import com.futuredyme.Data.Tessellation.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Controls the allocation availability of cycles.
 * Examples: FormGroupBox (unless students are exactly aligned in their attendance), YearGroupCycleBox <br/>
 * <b>Needs an observer pattern method to ring fence allocations that aren't urgent but are constrained.</b>
 */
public abstract class AbstractCycleBox implements TessellationBox<CycleFactory, CycleFactoryWorkerGrouping>, ResourceMonitor {

    protected static final AtomicInteger containerCount = new AtomicInteger();
    protected final int id;
    protected final Map<Worker<CycleFactory, CycleFactoryWorkerGrouping>, Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>>> workerToDomainSetMap = new HashMap<>();
    protected final Map<Worker<CycleFactory, CycleFactoryWorkerGrouping>, CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> workerToOccupierMap = new HashMap<>();
    protected Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> unMappedWorkersCache =null;
    protected final Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> cyclesAtThisLevel = new HashSet<>();
    protected Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomains;
    protected List<Observer> observers = new ArrayList<>();
    protected MultiLayerCycleBox parentBox;
    protected String description;
    protected Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> domainsWithAvailabilityCache;

    public ServicePartyRole getOwner() {
        return owner;
    }

    protected ServicePartyRole owner;


    public AbstractCycleBox(@NotNull Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomains) {
        id = containerCount.incrementAndGet();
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
    public boolean assignWorkerGrouping(@NotNull WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> workerGrouping, CanTessellate<CycleFactory, CycleFactoryWorkerGrouping> occupier) {
        Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> units = workerGrouping.getWorkers();
        boolean modification = false;
        if (occupier == null) {
            for (Worker<CycleFactory, CycleFactoryWorkerGrouping> unit : units) {
                boolean nextModification = workerToOccupierMap.remove(unit) != null;
                modification = modification || nextModification;
            }
        } else {
            HashSet<Worker<CycleFactory, CycleFactoryWorkerGrouping>> timetablePeriods = new HashSet<>(workerToDomainSetMap.keySet());
            timetablePeriods.removeAll(this.getMappedWorkersIncludingChildren());
            if (timetablePeriods.containsAll(units)) {
                for (Worker<CycleFactory, CycleFactoryWorkerGrouping> timetablePeriod : units) {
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

    private void updateScarcityFactors(WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> workerGrouping) {
        Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomainSet = workerGrouping.getWorkers().stream().map(workerToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
        Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> unMappedWorkersFullHierarchy = getUnMappedWorkersFullHierarchy();
        for (WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryWorkerDomain : workerDomainSet) {
            HashSet<WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping>> workerGroupings = new HashSet<>(cycleFactoryWorkerDomain.getAllSubDomains());
            Set<WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping>> groupingToRemove = new HashSet<>();
            for (WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> grouping : workerGroupings) {
                Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> workers = grouping.getWorkers();
                boolean keep = true;
                for (Worker<CycleFactory, CycleFactoryWorkerGrouping> worker : workers) {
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
            for (WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> grouping : workerGroupings) {
                grouping.setScarcityFactor(updatedFactor);
            }
        }
    }

    @Override
    public boolean contains(CanTessellate<CycleFactory, CycleFactoryWorkerGrouping> iCanTessellate) {
        return cyclesAtThisLevel.contains(iCanTessellate);
    }

    @Override
    public boolean excludes(CanTessellate<CycleFactory, CycleFactoryWorkerGrouping> iCanTessellate) {
//        if (!(iCanTessellate instanceof LessonCycle)) return true;
        Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> occupied = new HashSet<>(getMappedWorkersIncludingChildren());
        occupied.addAll(getMappedWorkersIncludingParents());
        List<Worker<CycleFactory, CycleFactoryWorkerGrouping>> overlappingWorkers = iCanTessellate.getShape().stream()
                .filter(occupied::contains)
                .toList();
        if (overlappingWorkers.isEmpty()) return false;

//        return !overlappingWorkers.stream()
//                .filter(workerToOccupierMap::containsKey)
//                .allMatch(timetablePeriod -> workerToOccupierMap.get(timetablePeriod).equals(iCanTessellate));
        return true;

    }

    @Override
    public boolean add(CanTessellate<CycleFactory, CycleFactoryWorkerGrouping> canTessellate) {
        if (excludes(canTessellate)) return false;
        cyclesAtThisLevel.add(canTessellate);
        canTessellate.getShape().forEach(worker -> workerToOccupierMap.putIfAbsent(worker, canTessellate));
        return true;
    }

    public Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> getCompletedCanTessellates() {
        return workerToOccupierMap.values().stream().filter(CanTessellate::getCompletedStatus).collect(Collectors.toSet());
    }

    public Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> getCompletedCanTessellatesIncludingParents() {
        HashSet<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> canTessellates = new HashSet<>(getCompletedCanTessellates());
        if (parentBox != null) canTessellates.addAll(parentBox.getCompletedCanTessellatesIncludingParents());
        return canTessellates;
    }

    @Override
    public boolean remove(CanTessellate<CycleFactory, CycleFactoryWorkerGrouping> iCanTessellate) {
        return cyclesAtThisLevel.remove(iCanTessellate);
    }

    @Override
    public @NotNull Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> getContents() {
        return Collections.unmodifiableSet(cyclesAtThisLevel);
    }

    @Override
    public @NotNull Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> getContentsIncludingParents() {
        Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> contents = new HashSet<>(this.getContents());
        if (this.parentBox != null) contents.addAll(parentBox.getContentsIncludingParents());
        return contents;
    }

    @Override
    public CanTessellate<CycleFactory, CycleFactoryWorkerGrouping> getEmployerOf(Worker<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryWorker) {
        if (workerToOccupierMap.containsKey(cycleFactoryWorker)) {
            return workerToOccupierMap.get(cycleFactoryWorker);
        } else if (parentBox != null) {
            return parentBox.getEmployerOf(cycleFactoryWorker);
        }
        return null;
    }

    @Override
    @NotNull
    public Set<WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping>> getWorkerGroupings() {
        return getDomains().stream().flatMap(aDomain -> aDomain.getAllSubDomains().stream()).collect(Collectors.toSet());
    }

    @Override
    public @NotNull Set<WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping>> getWorkerGroupings(int workerGroupingSize) {
        return getWorkerGroupings().stream().filter(subD -> subD.getSize() == workerGroupingSize).collect(Collectors.toSet());
    }

    @Override
    public Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> getDomains(WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> workerGrouping) {
        return workerGrouping.getWorkers().stream().map(workerToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
    }

    @Override
    public Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> getDomainsWithAvailability() {
        if (domainsWithAvailabilityCache == null) {
            HashSet<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> domainsAvailableHashSet = new HashSet<>();
            HashSet<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> domainsHashSetUnchecked = new HashSet<>(this.workerDomains);
            Deque<Worker<CycleFactory, CycleFactoryWorkerGrouping>> unmappedWorkerDeque = new ArrayDeque<>(getUnMappedWorkersFullHierarchy());
            while (!domainsHashSetUnchecked.isEmpty() && !unmappedWorkerDeque.isEmpty()) {
                Worker<CycleFactory, CycleFactoryWorkerGrouping> nextAvailableWorker = unmappedWorkerDeque.poll();
                Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomainSet = workerToDomainSetMap.get(nextAvailableWorker);
                domainsAvailableHashSet.addAll(workerDomainSet);
                domainsHashSetUnchecked.removeAll(workerDomainSet);
            }
            domainsWithAvailabilityCache = domainsAvailableHashSet;
        }
        return domainsWithAvailabilityCache;
    }

    @Override
    public Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> getMappedWorkersIncludingParents() {
        Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> mappedUnits = workerToOccupierMap.isEmpty() ? new HashSet<>() : new HashSet<>(workerToOccupierMap.keySet());
        if (parentBox != null) {
            mappedUnits.addAll(parentBox.getMappedWorkersIncludingParents());
        }
        return mappedUnits;
    }

    @Override
    public Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> getMappedWorkersIncludingChildren() {
        return workerToOccupierMap.keySet();
    }

    @Override
    public Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> getUnMappedWorkersThisLevel() {
        HashSet<Worker<CycleFactory, CycleFactoryWorkerGrouping>> timetablePeriods = new HashSet<>(workerToDomainSetMap.keySet());
        timetablePeriods.removeAll(workerToOccupierMap.keySet());
        return timetablePeriods;
    }

    @Override
    public Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> getUnMappedWorkersIncludingParents() {
        HashSet<Worker<CycleFactory, CycleFactoryWorkerGrouping>> unmappedPeriods = new HashSet<>(getUnMappedWorkersThisLevel());
        if (parentBox != null) unmappedPeriods.removeAll(parentBox.getMappedWorkersIncludingParents());
        return unmappedPeriods;
    }

    @Override
    public Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> getUnMappedWorkersFullHierarchy() {
        if (unMappedWorkersCache == null) {
            Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> unMappedUnitsFullHierarchy = new HashSet<>(getUnMappedWorkersThisLevel());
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
        if (parentBox != null) {
            parentBox.notifyThisLevel();
            parentBox.propagateNotifyUpwards();
        }
    }


    public boolean setParent(MultiLayerCycleBox pMultiLayerCycleBox) {
        if (pMultiLayerCycleBox == null)
            throw new IllegalArgumentException("To set as null, use .clearParent() - " + this);
        if (this.parentBox != null) {
            parentBox.unAlignBox(this);
        }
        parentBox = pMultiLayerCycleBox;

        return true;
    }


    @Override
    public void clearParent() {
        this.parentBox = null;
    }


    public MultiLayerCycleBox getParent() {
        return this.parentBox;
    }

    public String getDescription() {
        return description;
    }


    public AbstractCycleBox setDescription(String description) {
        this.description = description;
        return this;
    }

    @Override
    public int compareTo(@NotNull TessellationBox<CycleFactory, CycleFactoryWorkerGrouping> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getUnMappedWorkersFullHierarchy().size() - otherTessellationBox.getUnMappedWorkersFullHierarchy().size();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }

    abstract protected void propagateNotifyDownwards();

    @Override
    public Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> getDomains() {
        return Collections.unmodifiableSet(workerDomains);
    }

    @Override
    public int getDegreeOfNesting() {
        if (parentBox==null) return 0;
        else return this.parentBox.getDegreeOfNesting() + 1;
    }

    public int getId() {
        return this.id;
    }
}
