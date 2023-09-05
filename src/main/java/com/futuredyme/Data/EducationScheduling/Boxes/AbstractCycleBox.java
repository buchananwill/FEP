package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Observer;
import com.futuredyme.Data.Tessellation.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Controls the allocation availability of cycles that synchronise attendance across individual CycleBox layers.
 * (This is the majority of LessonCycles.)
 * Examples: FormGroupBox (unless students are exactly aligned in their attendance), YearGroupCycleBox
 */
public abstract class AbstractCycleBox<P extends Person> implements TessellationBox<TimetablePeriod> {

    protected static final AtomicInteger containerCount = new AtomicInteger();
    protected final int id;
    protected final Map<TimetablePeriod, Set<Domain<TimetablePeriod>>> unitToDomainSetMap = new HashMap<>();
    protected final Map<TimetablePeriod, CanTessellate<TimetablePeriod>> unitToOccupierMap = new HashMap<>();
    protected final Map<TimetablePeriod, SubDomain<TimetablePeriod>> unitToSubDomainMap = new HashMap<>();
    protected Set<Domain<TimetablePeriod>> domains;
    protected Capacity<TimetablePeriod> residualCache = null;
    protected List<Observer> observers = new ArrayList<>();
    protected MultiLayerCycleBox<? extends Person> parentBox;
    protected String description;

    public AbstractCycleBox(Set<Domain<TimetablePeriod>> domains) {
        id = containerCount.incrementAndGet();
        this.domains = domains;
        performUnitToDomainMapping();
    }

    protected void performUnitToDomainMapping() {
        domains.forEach(domain ->
                domain.unitsInThisDomain().forEach(unit ->
                        unitToDomainSetMap.computeIfAbsent(unit, k -> new HashSet<>()).add(domain))
        );
    }

    public Set<TimetablePeriod> getMappedUnitsIncludingParents() {
        Set<TimetablePeriod> mappedUnits = unitToOccupierMap.isEmpty() ? new HashSet<>() : new HashSet<>(unitToOccupierMap.keySet());
        if (parentBox != null) {
            mappedUnits.addAll(parentBox.getMappedUnitsIncludingParents());
        }
        return mappedUnits;
    }

    @Override
    public Set<TimetablePeriod> getUnMappedUnitsIncludingParents() {
        HashSet<TimetablePeriod> unmappedPeriods = new HashSet<>(getUnMappedUnitsThisLevel());
        if (parentBox != null) unmappedPeriods.removeAll(parentBox.getMappedUnitsIncludingParents());
        return unmappedPeriods;
    }

    @Override
    public boolean assignSubDomain(SubDomain<TimetablePeriod> subDomain, CanTessellate<TimetablePeriod> occupier) {
        HashSet<TimetablePeriod> timetablePeriods = new HashSet<>(unitToDomainSetMap.keySet());
        timetablePeriods.removeAll(this.getMappedUnitsIncludingChildren());
        if (timetablePeriods.containsAll(subDomain.getUnits())) {
            subDomain.getUnits().forEach(timetablePeriod -> {
                        unitToOccupierMap.put(timetablePeriod, occupier);
                        unitToSubDomainMap.put(timetablePeriod, subDomain);
                    }
            );
            notifyObservers();
            return true;
        } else return false;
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
    public long countLocalAvailability(int subDomainSize) {
        Set<SubDomain<TimetablePeriod>> setOfSubDomains = getSubDomains();
        return setOfSubDomains.stream()
                .filter(subDomain -> subDomain.getSize() == subDomainSize)
                .filter(this::subDomainIsAvailable)
                .count();
    }

    @NotNull
    protected Set<SubDomain<TimetablePeriod>> getSubDomains() {
        return getDomains().stream().flatMap(aDomain -> aDomain.getAllSubDomains().stream()).collect(Collectors.toSet());
    }

    @Override
    public boolean subDomainIsAvailable(SubDomain<TimetablePeriod> uSubDomain) {
        return uSubDomain.getUnits().stream().noneMatch(unitToOccupierMap::containsKey);
    }

    @Override
    public boolean contains(CanTessellate<TimetablePeriod> iCanTessellate) {
        Set<CanTessellate<TimetablePeriod>> contents = getContents();
        return contents.contains(iCanTessellate);
    }

    @Override
    public Set<CanTessellate<TimetablePeriod>> getContentsIncludingParents() {
        Set<CanTessellate<TimetablePeriod>> contents = new HashSet<>(this.getContents());
        if (this.parentBox!=null) contents.addAll(parentBox.getContentsIncludingParents());
        return contents;
    }

    @Override
    public boolean excludes(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (!(iCanTessellate instanceof LessonCycle candidateLessonCycle)) return true;
        Capacity<TimetablePeriod> residual = getResidual();
        if (candidateLessonCycle.getNumPeriods() > residual.getSize()) return true;
        return !((LessonCycle) iCanTessellate).stream().allMatch(timetablePeriod -> residual.getShape().contains(timetablePeriod));
    }

    @Override
    public boolean couldInclude(CanTessellate<TimetablePeriod> iCanTessellate) {
        return !excludes(iCanTessellate);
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
    public Set<TimetablePeriod> getUnMappedUnitsThisLevel() {
        HashSet<TimetablePeriod> timetablePeriods = new HashSet<>(unitToDomainSetMap.keySet());
        timetablePeriods.removeAll(unitToOccupierMap.keySet());
        return timetablePeriods;
    }

    @Override
    public Set<TimetablePeriod> getMappedUnitsIncludingChildren() {
        return unitToOccupierMap.keySet();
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
        int capacityComparison = this.getResidual().getSize() - otherTessellationBox.getResidual().getSize();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }
}
