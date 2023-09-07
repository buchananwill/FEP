package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.School.RaisePriorityAllocation;
import com.futuredyme.Data.EducationScheduling.School.ResourceMonitor;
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
public abstract class AbstractCycleBox<P extends Person> implements TessellationBox<TimetablePeriod>, ResourceMonitor<CycleFactory, LessonTime> {

    protected static final AtomicInteger containerCount = new AtomicInteger();
    protected final int id;
    protected final Map<TimetablePeriod, Set<Domain<TimetablePeriod>>> unitToDomainSetMap = new HashMap<>();
    protected final Map<TimetablePeriod, CanTessellate<TimetablePeriod>> unitToOccupierMap = new HashMap<>();
    protected final Set<CanTessellate<TimetablePeriod>> cyclesAtThisLevel = new HashSet<>();
    protected Set<Domain<TimetablePeriod>> domains;
    protected List<Observer> observers = new ArrayList<>();
    protected MultiLayerCycleBox<? extends Person> parentBox;
    protected String description;
    protected Map<Integer, Set<CycleFactory>> alerts = new HashMap<>();
    protected RaisePriorityAllocation raisePriorityAllocation;

    public AbstractCycleBox(Set<Domain<TimetablePeriod>> domains, RaisePriorityAllocation raisePriorityAllocation) {
        id = containerCount.incrementAndGet();
        this.domains = domains;
        performUnitToDomainMapping();
        this.raisePriorityAllocation = raisePriorityAllocation;
    }

    @Override
    public void yellowAlertResourceLimit(CycleFactory consumer, int resourceSize) {
        alerts.computeIfAbsent(resourceSize, k -> new HashSet<>()).add(consumer);
        alerts.forEach(this::checkYellowAlertLevel);
    }

    private void checkYellowAlertLevel(Integer integer, Set<CycleFactory> cycleFactories) {
        int maxBandwidth = integer * cycleFactories.size();
        Set<TimetablePeriod> unMappedUnitsFullHierarchy = getUnMappedUnitsFullHierarchy();
        domains.forEach(domain -> {
            HashSet<TimetablePeriod> timetablePeriods = new HashSet<>(domain.unitsInThisDomain());
            timetablePeriods.retainAll(unMappedUnitsFullHierarchy);
            if (timetablePeriods.size() == maxBandwidth) {
                Set<LessonTime> lessonTimeSet = timetablePeriods.stream().map(LessonTime::new).collect(Collectors.toSet());
                System.out.println("Yellow Alert");
                raisePriorityAllocation.priorityAllocation(cycleFactories, lessonTimeSet);
            }
        });
    }

    @Override
    public void redAlertResourceLimit(CycleFactory consumer, LessonTime resource) {
        System.out.println("Red Alert");
        raisePriorityAllocation.priorityAllocation(Set.of(consumer), Set.of(resource));
    }

    private void performUnitToDomainMapping() {
        domains.forEach(domain ->
                domain.unitsInThisDomain().forEach(unit ->
                        unitToDomainSetMap.computeIfAbsent(unit, k -> new HashSet<>()).add(domain))
        );
    }

    @Override
    public boolean assignSubDomain(@NotNull SubDomain<TimetablePeriod> subDomain, CanTessellate<TimetablePeriod> occupier) {
        Set<TimetablePeriod> units = subDomain.getUnits();
        if (occupier == null) {
            units.forEach(unitToOccupierMap::remove);
            notifyObservers();
        }
        HashSet<TimetablePeriod> timetablePeriods = new HashSet<>(unitToDomainSetMap.keySet());
        timetablePeriods.removeAll(this.getMappedUnitsIncludingChildren());
        if (timetablePeriods.containsAll(units)) {
            units.forEach(timetablePeriod -> {
                        unitToOccupierMap.put(timetablePeriod, occupier);
                    }
            );
            notifyObservers();
            return true;
        } else return false;
    }

    @Override
    public boolean contains(CanTessellate<TimetablePeriod> iCanTessellate) {
        return cyclesAtThisLevel.contains(iCanTessellate);
    }

    @Override
    public boolean excludes(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (!(iCanTessellate instanceof LessonCycle candidateLessonCycle)) return true;
        Set<TimetablePeriod> occupied = new HashSet<>(getMappedUnitsIncludingChildren());
        occupied.addAll(getMappedUnitsIncludingParents());
        return !iCanTessellate.getShape().stream()
                .filter(occupied::contains)
                .allMatch(timetablePeriod -> unitToOccupierMap.get(timetablePeriod).equals(iCanTessellate));

    }

    @Override
    public boolean add(CanTessellate<TimetablePeriod> canTessellate) {
        if (excludes(canTessellate)) return false;
        cyclesAtThisLevel.add(canTessellate);
        return true;
    }

    @Override
    public boolean remove(CanTessellate<TimetablePeriod> iCanTessellate) {
        return cyclesAtThisLevel.remove(iCanTessellate);
    }

    @Override
    public @NotNull Set<CanTessellate<TimetablePeriod>> getContents() {
        return Collections.unmodifiableSet(cyclesAtThisLevel);
    }

    @Override
    public @NotNull Set<CanTessellate<TimetablePeriod>> getContentsIncludingParents() {
        Set<CanTessellate<TimetablePeriod>> contents = new HashSet<>(this.getContents());
        if (this.parentBox!=null) contents.addAll(parentBox.getContentsIncludingParents());
        return contents;
    }

    @Override
    public CanTessellate<TimetablePeriod> getOwnerOf(TimetablePeriod tessellationUnit) {
        if (unitToOccupierMap.containsKey(tessellationUnit)) {
            return unitToOccupierMap.get(tessellationUnit);
        } else if (parentBox!=null) {
            return parentBox.getOwnerOf(tessellationUnit);
        }
        return null;
    }

    @Override
    @NotNull
    public Set<SubDomain<TimetablePeriod>> getSubDomains() {
        return getDomains().stream().flatMap(aDomain -> aDomain.getAllSubDomains().stream()).collect(Collectors.toSet());
    }

    @Override
    public Set<Domain<TimetablePeriod>> getDomains(SubDomain<TimetablePeriod> subDomain) {
        return subDomain.getUnits().stream().map(unitToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
    }

    @Override
    public Set<Domain<TimetablePeriod>> getDomainsWithAvailability() {
        HashSet<Domain<TimetablePeriod>> domainsAvailableHashSet = new HashSet<>();
        HashSet<Domain<TimetablePeriod>> domainsHashSetUnchecked = new HashSet<>(this.domains);
        Deque<TimetablePeriod> timetablePeriodDeque = new ArrayDeque<>(unitToDomainSetMap.keySet());
        while (!domainsHashSetUnchecked.isEmpty() && !timetablePeriodDeque.isEmpty()) {
            TimetablePeriod nextTimetablePeriod = timetablePeriodDeque.poll();
            if (!unitToOccupierMap.containsKey(nextTimetablePeriod)) {
                Set<Domain<TimetablePeriod>> domainSet = unitToDomainSetMap.get(nextTimetablePeriod);
                domainsAvailableHashSet.addAll(domainSet);
                domainsHashSetUnchecked.removeAll(domainSet);
            }
        }
        return domainsAvailableHashSet;
    }

    @Override
    public Set<TimetablePeriod> getMappedUnitsIncludingParents() {
        Set<TimetablePeriod> mappedUnits = unitToOccupierMap.isEmpty() ? new HashSet<>() : new HashSet<>(unitToOccupierMap.keySet());
        if (parentBox != null) {
            mappedUnits.addAll(parentBox.getMappedUnitsIncludingParents());
        }
        return mappedUnits;
    }

    @Override
    public Set<TimetablePeriod> getMappedUnitsIncludingChildren() {
        return unitToOccupierMap.keySet();
    }

    @Override
    public Set<TimetablePeriod> getUnMappedUnitsThisLevel() {
        HashSet<TimetablePeriod> timetablePeriods = new HashSet<>(unitToDomainSetMap.keySet());
        timetablePeriods.removeAll(unitToOccupierMap.keySet());
        return timetablePeriods;
    }

    @Override
    public Set<TimetablePeriod> getUnMappedUnitsIncludingParents() {
        HashSet<TimetablePeriod> unmappedPeriods = new HashSet<>(getUnMappedUnitsThisLevel());
        if (parentBox != null) unmappedPeriods.removeAll(parentBox.getMappedUnitsIncludingParents());
        return unmappedPeriods;
    }

    @Override
    public Set<TimetablePeriod> getUnMappedUnitsFullHierarchy() {
        Set<TimetablePeriod> unMappedUnitsThisLevel = new HashSet<>(getUnMappedUnitsThisLevel());
        unMappedUnitsThisLevel.removeAll(getMappedUnitsIncludingParents());
        unMappedUnitsThisLevel.removeAll(getMappedUnitsIncludingChildren());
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
    public void notifyObservers() {
        for (Observer o :
                observers) {
            o.update();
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
    public int compareTo(@NotNull TessellationBox<TimetablePeriod> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getUnMappedUnitsFullHierarchy().size() - otherTessellationBox.getUnMappedUnitsFullHierarchy().size();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }
}
