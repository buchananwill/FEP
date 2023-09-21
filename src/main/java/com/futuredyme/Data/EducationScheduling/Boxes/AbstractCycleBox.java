package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.School.RaisePriorityAllocation;
import com.futuredyme.Data.EducationScheduling.School.ResourceMonitor;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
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
public abstract class AbstractCycleBox<P extends Person> implements TessellationBox<CycleFactory>, ResourceMonitor<CycleFactory> {

    protected static final AtomicInteger containerCount = new AtomicInteger();
    protected final int id;
    protected final Map<Worker<CycleFactory>, Set<WorkerDomain<CycleFactory>>> workerToDomainSetMap = new HashMap<>();
    protected final Map<Worker<CycleFactory>, CanTessellate<CycleFactory>> workerToOccupierMap = new HashMap<>();
    protected final Set<CanTessellate<CycleFactory>> cyclesAtThisLevel = new HashSet<>();
    protected Set<WorkerDomain<CycleFactory>> workerDomains;
    protected List<Observer> observers = new ArrayList<>();
    protected MultiLayerCycleBox<? extends Person> parentBox;
    protected String description;
//    protected Map<Integer, Set<CycleFactory>> yellowAlerts = new HashMap<>();
    protected Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels = new HashMap<>();
    protected RaisePriorityAllocation<CycleFactory> raisePriorityAllocation;

    public AbstractCycleBox(@NotNull Set<WorkerDomain<CycleFactory>> workerDomains, RaisePriorityAllocation<CycleFactory> raisePriorityAllocation) {
        id = containerCount.incrementAndGet();
        this.workerDomains = workerDomains;
        performUnitToDomainMapping();
        this.raisePriorityAllocation = raisePriorityAllocation;
    }

    @Override
    public void yellowAlertResourceLimit(AlertLevel<CycleFactory> factoryAlertLevel) {
//        yellowAlerts.computeIfAbsent(resourceSize, k -> new HashSet<>()).add(consumer);
//        yellowAlerts.forEach(this::checkYellowAlertLevel);
        alertLevels.put(factoryAlertLevel.getAlertOwner(), factoryAlertLevel);
    }

    private void checkYellowAlertLevel(Integer integer, Set<CycleFactory> cycleFactories) {
        int maxBandwidth = integer * cycleFactories.size();
        Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy = getUnMappedWorkersFullHierarchy();
        Set<WorkerDomain<CycleFactory>> unusedDomainsOnYellowAlert = cycleFactories.stream().map(CycleFactory::getUnusedDomains).flatMap(Set::stream).collect(Collectors.toSet());
        unusedDomainsOnYellowAlert.forEach(domain -> {
            HashSet<Worker<CycleFactory>> timetablePeriods = new HashSet<>(domain.workersInThisDomain());
            timetablePeriods.retainAll(unMappedWorkersFullHierarchy);
            if (timetablePeriods.size() == maxBandwidth && cycleFactories.stream().allMatch(cycleFactory -> cycleFactory.getUnusedDomains().contains(domain))) {
                Set<WorkerGrouping<CycleFactory>> lessonTimeSet = timetablePeriods.stream().map(cycleFactoryWorker -> (TimetablePeriod) cycleFactoryWorker).map(LessonTime::new).collect(Collectors.toSet());
                System.out.println("Yellow Alert");
                raisePriorityAllocation.priorityAllocation(cycleFactories, lessonTimeSet, this);
            }
        });
    }

    @Override
    public void redAlertResourceLimit(CycleFactory consumer, WorkerGrouping<CycleFactory> resource) {
        System.out.println("Red Alert");
        raisePriorityAllocation.priorityAllocation(Set.of(consumer), Set.of(resource), this);
    }

    private void performUnitToDomainMapping() {
        workerDomains.forEach(domain ->
                domain.workersInThisDomain().forEach(worker ->
                        workerToDomainSetMap.computeIfAbsent(worker, k -> new HashSet<>()).add(domain))
        );
    }

    @Override
    public boolean assignWorkerGrouping(@NotNull WorkerGrouping<CycleFactory> workerGrouping, CanTessellate<CycleFactory> occupier) {
        Set<Worker<CycleFactory>> units = workerGrouping.getWorkerUnits();
        boolean modification = false;
        if (occupier == null) {
            for (Worker<CycleFactory> unit : units) {
                boolean nextModification = workerToOccupierMap.remove(unit) != null;
                modification = modification || nextModification;
            }
        } else {
            HashSet<Worker<CycleFactory>> timetablePeriods = new HashSet<>(workerToDomainSetMap.keySet());
            timetablePeriods.removeAll(this.getMappedWorkersIncludingChildren());
            if (timetablePeriods.containsAll(units)) {
                for (Worker<CycleFactory> timetablePeriod : units) {
                    boolean nextModification = workerToOccupierMap.put(timetablePeriod, occupier) != occupier;
                    modification = modification || nextModification;
                }
            }
        }
            return modification;
    }

    @Override
    public boolean contains(CanTessellate<CycleFactory> iCanTessellate) {
        return cyclesAtThisLevel.contains(iCanTessellate);
    }

    @Override
    public Map<CycleFactory, AlertLevel<CycleFactory>> getAlertLevels() {
        /* I need to know:
           1. Which cycle factories have raised yellow alerts.
           2. Which domains they still need allocations in.
           3. Make a map of domains to factories needing a protected resource in this domain.
           4. For each domain in the map:
                a) designate the unmapped units as protected workerGrouping
                b) with an allocation limit equal to the number of factories in the set mapped to that domain.
           5. Return this set of Protected Workers
        * */

//        return AbstractCycleBox.getProtectedWorkers(yellowAlerts, getUnMappedUnitsFullHierarchy());
        return alertLevels;

    }


    /*
    @NotNull
    private static Set<ProtectedWorkers<CycleFactory>> getProtectedWorkers(Map<Integer, Set<CycleFactory>> yellowAlerts1, Set<Worker<CycleFactory>> unmappedUnits) {
        Set<ProtectedWorkers<CycleFactory>> masterSetProtectedResources = new HashSet<>();
        for (Map.Entry<Integer, Set<CycleFactory>> tokenSizeToFactorySetEntry : yellowAlerts1.entrySet()) {
            Map<Domain<Worker<CycleFactory>>, Set<CycleFactory>> mapOfYellowAlertDomains = new HashMap<>();
            Map<CycleFactory, Set<Domain<Worker<CycleFactory>>>> mapOfFactoriesWithAlerts = new HashMap<>();
            for (CycleFactory factory : tokenSizeToFactorySetEntry.getValue()) {
                if (factory.getUnfulfilledTokens().isEmpty()) continue;
                mapOfFactoriesWithAlerts.put(factory, factory.getUnusedDomains());
            }
            for (Map.Entry<CycleFactory, Set<Domain<Worker<CycleFactory>>>> factoryToUnusedDomainsSet : mapOfFactoriesWithAlerts.entrySet()) {
                CycleFactory cycleFactoryKey = factoryToUnusedDomainsSet.getKey();
                Set<Domain<Worker<CycleFactory>>> domainsForThisFactory = factoryToUnusedDomainsSet.getValue();
                for (Domain<Worker<CycleFactory>> yellowAlertDomain : domainsForThisFactory) {
                    mapOfYellowAlertDomains.computeIfAbsent(yellowAlertDomain, k -> new HashSet<>()).add(cycleFactoryKey);
                }
            }
            Set<ProtectedWorkers<CycleFactory>> protectedWorkersHashSet = new HashSet<>();
            for (Map.Entry<Domain<Worker<CycleFactory>>, Set<CycleFactory>> domainOnYellowAlertEntry : mapOfYellowAlertDomains.entrySet()) {
                Set<TaskSource<CycleFactory>> taskSources = domainOnYellowAlertEntry.getValue()
                        .stream()
                        .map((cycleFactory -> (TaskSource<CycleFactory>) cycleFactory))
                        .collect(Collectors.toSet());
                Set<WorkerGrouping<CycleFactory>> remainingWorkerGroupings =
                        Domain.getRemainingWorkerGroupings(tokenSizeToFactorySetEntry.getKey(), domainOnYellowAlertEntry.getKey(), unmappedUnits);
                ProtectedWorkers<CycleFactory> cycleFactoryProtectedWorkers = new ProtectedWorkers<>(
                        remainingWorkerGroupings,
                        taskSources
                );
                protectedWorkersHashSet.add(cycleFactoryProtectedWorkers);
            }
            masterSetProtectedResources.addAll(protectedWorkersHashSet);
        }
        return masterSetProtectedResources;
    }


     */

    @Override
    public boolean excludes(CanTessellate<CycleFactory> iCanTessellate) {
        if (!(iCanTessellate instanceof LessonCycle)) return true;
        Set<Worker<CycleFactory>> occupied = new HashSet<>(getMappedWorkersIncludingChildren());
        occupied.addAll(getMappedWorkersIncludingParents());
        return !iCanTessellate.getShape().stream()
                .filter(occupied::contains)
                .allMatch(timetablePeriod -> {
                    if (!workerToOccupierMap.containsKey(timetablePeriod)) return true;
                    else return workerToOccupierMap.get(timetablePeriod).equals(iCanTessellate);
                });

    }

    @Override
    public boolean add(CanTessellate<CycleFactory> canTessellate) {
        if (excludes(canTessellate)) return false;
        cyclesAtThisLevel.add(canTessellate);
        canTessellate.getShape().forEach(worker -> workerToOccupierMap.putIfAbsent(worker, canTessellate));
        return true;
    }

    @Override
    public boolean remove(CanTessellate<CycleFactory> iCanTessellate) {
        return cyclesAtThisLevel.remove(iCanTessellate);
    }

    @Override
    public @NotNull Set<CanTessellate<CycleFactory>> getContents() {
        return Collections.unmodifiableSet(cyclesAtThisLevel);
    }

    @Override
    public @NotNull Set<CanTessellate<CycleFactory>> getContentsIncludingParents() {
        Set<CanTessellate<CycleFactory>> contents = new HashSet<>(this.getContents());
        if (this.parentBox!=null) contents.addAll(parentBox.getContentsIncludingParents());
        return contents;
    }

    @Override
    public CanTessellate<CycleFactory> getEmployerOf(Worker<CycleFactory> cycleFactoryWorker) {
        if (workerToOccupierMap.containsKey(cycleFactoryWorker)) {
            return workerToOccupierMap.get(cycleFactoryWorker);
        } else if (parentBox!=null) {
            return parentBox.getEmployerOf(cycleFactoryWorker);
        }
        return null;
    }

    @Override
    @NotNull
    public Set<WorkerGrouping<CycleFactory>> getWorkerGroupings() {
        return getDomains().stream().flatMap(aDomain -> aDomain.getAllSubDomains().stream()).collect(Collectors.toSet());
    }

    @Override
    public @NotNull Set<WorkerGrouping<CycleFactory>> getWorkerGroupings(int workerGroupingSize) {
        return getWorkerGroupings().stream().filter(subD -> subD.getSize()== workerGroupingSize).collect(Collectors.toSet());
    }

    @Override
    public Set<WorkerDomain<CycleFactory>> getDomains(WorkerGrouping<CycleFactory> workerGrouping) {
        return workerGrouping.getWorkerUnits().stream().map(workerToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
    }

    @Override
    public Set<WorkerDomain<CycleFactory>> getDomainsWithAvailability() {
        HashSet<WorkerDomain<CycleFactory>> domainsAvailableHashSet = new HashSet<>();
        HashSet<WorkerDomain<CycleFactory>> domainsHashSetUnchecked = new HashSet<>(this.workerDomains);
        Deque<Worker<CycleFactory>> unmappedWorkerDeque = new ArrayDeque<>(getUnMappedWorkersFullHierarchy());
        while (!domainsHashSetUnchecked.isEmpty() && !unmappedWorkerDeque.isEmpty()) {
            Worker<CycleFactory> nextAvailableWorker = unmappedWorkerDeque.poll();
                Set<WorkerDomain<CycleFactory>> workerDomainSet = workerToDomainSetMap.get(nextAvailableWorker);
                domainsAvailableHashSet.addAll(workerDomainSet);
                domainsHashSetUnchecked.removeAll(workerDomainSet);
        }
        return domainsAvailableHashSet;
    }

    @Override
    public Set<Worker<CycleFactory>> getMappedWorkersIncludingParents() {
        Set<Worker<CycleFactory>> mappedUnits = workerToOccupierMap.isEmpty() ? new HashSet<>() : new HashSet<>(workerToOccupierMap.keySet());
        if (parentBox != null) {
            mappedUnits.addAll(parentBox.getMappedWorkersIncludingParents());
        }
        return mappedUnits;
    }

    @Override
    public Set<Worker<CycleFactory>> getMappedWorkersIncludingChildren() {
        return workerToOccupierMap.keySet();
    }

    @Override
    public Set<Worker<CycleFactory>> getUnMappedWorkersThisLevel() {
        HashSet<Worker<CycleFactory>> timetablePeriods = new HashSet<>(workerToDomainSetMap.keySet());
        timetablePeriods.removeAll(workerToOccupierMap.keySet());
        return timetablePeriods;
    }

    @Override
    public Set<Worker<CycleFactory>> getUnMappedWorkersIncludingParents() {
        HashSet<Worker<CycleFactory>> unmappedPeriods = new HashSet<>(getUnMappedWorkersThisLevel());
        if (parentBox != null) unmappedPeriods.removeAll(parentBox.getMappedWorkersIncludingParents());
        return unmappedPeriods;
    }

    @Override
    public Set<Worker<CycleFactory>> getUnMappedWorkersFullHierarchy() {
        Set<Worker<CycleFactory>> unMappedUnitsThisLevel = new HashSet<>(getUnMappedWorkersThisLevel());
        unMappedUnitsThisLevel.removeAll(getMappedWorkersIncludingParents());
        unMappedUnitsThisLevel.removeAll(getMappedWorkersIncludingChildren());
        return unMappedUnitsThisLevel;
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
        for (Observer o :
                observers) {
            o.update();
        }
    }

    protected void propagateNotifyUpwards() {
        if (parentBox!=null) {
            parentBox.notifyThisLevel();
            parentBox.propagateNotifyUpwards();
        }
    }

    @Override
    public boolean setParent(MultiLayerCycleBox<? extends Person> pMultiLayerCycleBox) {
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

    @Override
    public MultiLayerCycleBox<? extends Person> getParent() {
        return this.parentBox;
    }

    public String getDescription() {
        return description;
    }


    public AbstractCycleBox<P> setDescription(String description) {
        this.description = description;
        return this;
    }

    @Override
    public int compareTo(@NotNull TessellationBox<CycleFactory> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getUnMappedWorkersFullHierarchy().size() - otherTessellationBox.getUnMappedWorkersFullHierarchy().size();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }

    abstract protected void propagateNotifyDownwards();

    @Override
    public Set<WorkerDomain<CycleFactory>> getDomains() {
        return Collections.unmodifiableSet(workerDomains);
    }
}
