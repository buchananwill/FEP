package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.*;
import com.futuredyme.Data.Tessellation.Observer;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Controls the allocation availability of cycles that synchronise attendance across individual CycleBox layers.
 * (This is the majority of LessonCycles.)
 * Examples: FormGroupBox (unless students are exactly aligned in their attendance), YearGroupCycleBox
 * */
public class MultiLayerCycleBox<P extends Person> implements TessellationBox<TimetablePeriod> {

    protected static final AtomicInteger containerCount = new AtomicInteger();
    protected final int id;
    protected final Set<CanTessellate<TimetablePeriod>> intersectedCycles = new HashSet<>();
    protected final Set<TessellationBox<TimetablePeriod>> boxLayers = new HashSet<TessellationBox<TimetablePeriod>>();
    private final Set<Domain<TimetablePeriod>> domains;
    private final Map<TimetablePeriod, Set<Domain<TimetablePeriod>>> unitToDomainSetMap = new HashMap<>();
    private final Map<TimetablePeriod, Occupier<TimetablePeriod>> unitToOccupierMap = new HashMap<>();
    protected Capacity<TimetablePeriod> residualCache = null;
    private List<Observer> observers = new ArrayList<>();

    public MultiLayerCycleBox(Set<Domain<TimetablePeriod>> domains) {
        id = containerCount.incrementAndGet();
        this.domains = domains;
        performUnitToDomainMapping();
    }

    private void performUnitToDomainMapping() {
        domains.forEach(domain ->
                domain.unitsInThisDomain().forEach(unit ->
                        unitToDomainSetMap.computeIfAbsent(unit, k -> new HashSet<>()).add(domain))
        );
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
    public boolean assignSubDomain(SubDomain<TimetablePeriod> subDomain, Occupier<TimetablePeriod> occupier) {
        if (!subDomain.getUnits().stream().allMatch(unitToDomainSetMap::containsKey)) return false;
        subDomain.getUnits().forEach(timetablePeriod ->
            unitToOccupierMap.put(timetablePeriod, occupier)
        );
        return true;
    }

    @Override
    public long countAvailability(int subDomainSize) {
        Set<SubDomain<TimetablePeriod>> setOfSubDomains = getSubDomains();
        return setOfSubDomains.stream()
                .filter(subDomain -> subDomain.getSize() == subDomainSize)
                .filter(this::subDomainIsAvailable)
                .count();
    }

    @NotNull
    private Set<SubDomain<TimetablePeriod>> getSubDomains() {
        return getDomains().stream().flatMap(aDomain -> aDomain.getAllSubDomains().stream()).collect(Collectors.toSet());
    }

    @Override
    public boolean subDomainIsAvailable(SubDomain<TimetablePeriod> uSubDomain) {
        return uSubDomain.getUnits().stream().noneMatch(unitToOccupierMap::containsKey);
    }

    @Override
    public int countBoxIntersections() {
        return boxLayers.size();
    }

    @Override
    public Capacity<TimetablePeriod> getTotalCapacity() {
        return getIntersectedCapacity(TessellationBox::getTotalCapacity);

    }

    @Override
    public Capacity<TimetablePeriod> getOccupied() {
        return getIntersectedCapacity(TessellationBox::getOccupied);
    }

    @Override
    public Capacity<TimetablePeriod> getResidual() {
        if (checkResidualCache()) return residualCache;
        residualCache = getIntersectedCapacity(TessellationBox::getResidual);
        return residualCache;
    }

    @Override
    public boolean contains(CanTessellate<TimetablePeriod> iCanTessellate) {
        Set<CanTessellate<TimetablePeriod>> contents = getContents();
        return contents.contains(iCanTessellate);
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
    public boolean add(CanTessellate<TimetablePeriod> iCanTessellate) {
        boolean alteration = false;
        LessonCycle lessonCycle = (LessonCycle) iCanTessellate;
        if (couldInclude(iCanTessellate)) {
            for (TessellationBox<TimetablePeriod> pLessonCycleBox : boxLayers) {
                alteration = pLessonCycleBox.add(lessonCycle) || alteration;
            }
        }
        if (alteration) {
            intersectedCycles.add(iCanTessellate);
            residualCache = null;
        }
        return alteration;
    }

    @Override
    public boolean remove(CanTessellate<TimetablePeriod> iCanTessellate) {
        boolean alteration = false;
        LessonCycle lessonCycle = (LessonCycle) iCanTessellate;
            for (TessellationBox<TimetablePeriod> pLessonCycleBox : boxLayers) {
                alteration = alteration || pLessonCycleBox.remove(lessonCycle);
            }
            if (alteration) {
                intersectedCycles.remove(iCanTessellate);
                residualCache = null;
            }
        return alteration;
    }

    @Override
    public Set<CanTessellate<TimetablePeriod>> getContents() {
        return boxLayers.stream()
                .map(TessellationBox::getContents)
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
    }

    @Override
    public List<CanTessellate<TimetablePeriod>> getOwnersOf(TimetablePeriod tessellationUnit) {
        return boxLayers.stream()
                .filter(tBox -> !tBox.getOwnersOf(tessellationUnit).isEmpty())
                .map(tBox -> tBox.getOwnersOf(tessellationUnit))
                .flatMap(Collection::stream)
                .toList();

    }

    @Override
    public boolean checkResidualCache() {
        return residualCache!=null && checkIntersectedCaches();
    }

    @Override
    public void clearCache() {
        residualCache = null;
        boxLayers.forEach(TessellationBox::clearCache);
    }

    @Override
    public Set<Domain<TimetablePeriod>> getDomains() {
        Set<Domain<TimetablePeriod>> domainSet = new HashSet<>();
        Set<Domain<TimetablePeriod>> domainsFromLayers = boxLayers.stream()
                .map(TessellationBox::getDomains)
                .flatMap(Set::stream).collect(Collectors.toSet());
        if (this.domains!=null) domainSet.addAll(this.domains);
        domainSet.addAll(domainsFromLayers);
        return domainSet;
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
    public Set<TimetablePeriod> getUnMappedUnits() {
        HashSet<TimetablePeriod> timetablePeriods = new HashSet<>(unitToDomainSetMap.keySet());
        timetablePeriods.removeAll(unitToOccupierMap.keySet());
        return timetablePeriods;
    }

    private boolean checkIntersectedCaches() {
        return boxLayers.stream().allMatch(TessellationBox::checkResidualCache);
    }

    private Capacity<TimetablePeriod> getIntersectedCapacity(
            Function<TessellationBox<TimetablePeriod>, Capacity<TimetablePeriod>> capacityExtractor) {
        if (boxLayers.isEmpty()) return new PeriodCapacity(new HashSet<>());
        ArrayList<TessellationBox<TimetablePeriod>> lessonCycleBoxes = new ArrayList<>(boxLayers);
        TessellationBox<TimetablePeriod> firstLessonCycleBox = lessonCycleBoxes.get(0);
        PeriodCapacity intersectedCapacity = new PeriodCapacity(capacityExtractor.apply(firstLessonCycleBox).getShape());

        for (int nextCycleBoxIndex = 1; nextCycleBoxIndex < lessonCycleBoxes.size(); nextCycleBoxIndex++) {
            TessellationBox<TimetablePeriod> nextLessonCycleBox = lessonCycleBoxes.get(nextCycleBoxIndex);
            intersectedCapacity = (PeriodCapacity) intersectedCapacity.getIntersectionOfCapacities(capacityExtractor.apply(nextLessonCycleBox));
        }
        return intersectedCapacity;
    }

    public Capacity<TimetablePeriod> projectIntersection(SingleLayerCycleBox<P> candidateBox) {
        Capacity<TimetablePeriod> candidateResidual = candidateBox.getResidual();
        Capacity<TimetablePeriod> residual = getResidual();
        return residual.getIntersectionOfCapacities(candidateResidual);
    }

    public boolean alignBox(TessellationBox<TimetablePeriod> boxToAlign) {
        boolean boxAligned = boxLayers.add(boxToAlign);
        if (boxAligned && !intersectedCycles.isEmpty()) {
            intersectedCycles.forEach(boxToAlign::add);
        }
        return boxAligned;
    }

    public boolean unAlignBox(SingleLayerCycleBox<P> boxToUnAlign) {
        boolean boxUnaligned = boxLayers.remove(boxToUnAlign);
        if (boxUnaligned && !intersectedCycles.isEmpty()) {
            intersectedCycles.forEach(boxToUnAlign::remove);
        }
        return boxUnaligned;
    }

    @Override
    public int compareTo(@NotNull TessellationBox<TimetablePeriod> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getResidual().getSize() - otherTessellationBox.getResidual().getSize();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }
}
