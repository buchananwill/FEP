package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.*;
import com.futuredyme.Data.Tessellation.Observer;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/** SingleLayerCycleBox is the base case for the nested structure of LessonCycle allocation dependencies. 
 * SingleLayerCycleBox comprises the full set of all LessonCycles attended by subscribers to the box, i.e.
 * this box is a single layer slice through the organisation's scheduling structure.
 * */
public class SingleLayerCycleBox<P extends Person> implements TessellationBox<TimetablePeriod> {

    protected static final AtomicInteger containerCount = new AtomicInteger();
    protected final int id;
    protected final Set<LessonCycle> lessonCycleSet = new HashSet<>();
    protected String description;
    protected Capacity<TimetablePeriod> residualCache = null;
    protected Capacity<TimetablePeriod> periodCapacity;
    private Set<Domain<TimetablePeriod>> domains;
    private final Map<TimetablePeriod, Set<Domain<TimetablePeriod>>> unitToDomainSetMap = new HashMap<>();
    private final Map<TimetablePeriod, Occupier<TimetablePeriod>> unitToOccupierMap = new HashMap<>();
    private Person owner;
    private Map<SubDomain<TimetablePeriod>, Occupier<TimetablePeriod>> subDomainOccupierMap = new HashMap<>();
    private final List<Observer> observers = new ArrayList<>();

    public SingleLayerCycleBox(PeriodCapacity periodCapacity, Set<Domain<TimetablePeriod>> domains) {
        this.domains = domains;
        this.id = containerCount.incrementAndGet();
        this.periodCapacity = periodCapacity;
        setDescription("Box " + id);
    }

    public SingleLayerCycleBox(PeriodCapacity periodCapacity) {
        this.domains = new HashSet<>();
        this.id = containerCount.incrementAndGet();
        this.periodCapacity = periodCapacity;
        setDescription("Box " + id);
    }

    public long countAvailability(int subDomainSize) {
        Set<SubDomain<TimetablePeriod>> setOfSubDomains = getSubDomains();
        return setOfSubDomains.stream()
                .filter(subDomain -> subDomain.getSize() == subDomainSize)
                .filter(this::subDomainIsAvailable)
                .count();
    }


    @Override
    public Set<Domain<TimetablePeriod>> getDomainsWithAvailability() {
        HashSet<Domain<TimetablePeriod>> domainAvailableHashSet = new HashSet<>();
        HashSet<Domain<TimetablePeriod>> domainHashSetUnchecked = new HashSet<>(this.domains);
        Deque<SubDomain<TimetablePeriod>> subDomains = new ArrayDeque<>(getSubDomains());
        while (!domainHashSetUnchecked.isEmpty() && !subDomains.isEmpty()) {
            SubDomain<TimetablePeriod> nextSubdomain = subDomains.poll();
            if (nextSubdomain.getUnits().stream().noneMatch(unitToOccupierMap::containsKey)) {
                nextSubdomain.getUnits().forEach(timetablePeriod -> {
                    Set<Domain<TimetablePeriod>> domainSet = unitToDomainSetMap.get(timetablePeriod);
                    domainAvailableHashSet.addAll(domainSet);
                    domainHashSetUnchecked.removeAll(domainSet);
                });
            }
        }
        return domainAvailableHashSet;
    }

    @Override
    public Set<TimetablePeriod> getUnMappedUnits() {
        HashSet<TimetablePeriod> timetablePeriods = new HashSet<>(unitToDomainSetMap.keySet());
        timetablePeriods.removeAll(unitToOccupierMap.keySet());
        return timetablePeriods;
    }

    private Set<SubDomain<TimetablePeriod>> getSubDomains() {
        return getDomains().stream().flatMap(aDomain -> aDomain.getAllSubDomains().stream()).collect(Collectors.toSet());
    }

    @Override
    public boolean subDomainIsAvailable(SubDomain<TimetablePeriod> uSubDomain) {
        return uSubDomain.getUnits().stream().noneMatch(unitToOccupierMap::containsKey);
    }

    public Person getOwner() {
        return owner;
    }

    public void setOwner(Person owner) {
        this.owner = owner;
        setDescription("Single Layer Box: " + owner.getFirstAndLastNames());
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getMinimumStudentVacancy() {
        int i = lessonCycleSet.stream().mapToInt(LessonCycle::getVacancies).min().orElse(0);
        return i;
    }

    public int size() {
        return lessonCycleSet.size();
    }

    public int countPeriods() {
        return getAllPeriods().size();
    }

private Set<TimetablePeriod> getAllPeriods() {
        return lessonCycleSet.stream().flatMap(LessonCycle::stream).collect(Collectors.toSet());
    }

    public Set<LessonCycle> getAll() {
        return new HashSet<>(lessonCycleSet);
    }

        @Override
    public int compareTo(TessellationBox<TimetablePeriod> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getResidual().getSize() - otherTessellationBox.getResidual().getSize();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof SingleLayerCycleBox<?> otherCycleSet)) return false;
        return id == otherCycleSet.id;
    }

    @Override
    public String toString() {
        return description;
//        String cyclesAsString = "";
//
//        for (LessonCycle cycle : lessonCycles) {
//            cyclesAsString = cyclesAsString.concat("\n " + cycle);
//        }
//
//        return "\n CycleSet{" + cyclesAsString + '}';
    }

    @Override
    public int countBoxIntersections() {
        return 1;
    }

    @Override
    public Capacity<TimetablePeriod> getTotalCapacity() {
        return periodCapacity;
    }

    @Override
    public Capacity<TimetablePeriod> getOccupied() {
        return new PeriodCapacity(lessonCycleSet.stream().flatMap(LessonCycle::stream).collect(Collectors.toSet()));
    }

    @Override
    public Capacity<TimetablePeriod> getResidual() {
        Capacity<TimetablePeriod> total = getTotalCapacity();
        Capacity<TimetablePeriod> occupied = getOccupied();
               residualCache = new PeriodCapacity(total.getShape().stream().filter(tp -> !occupied.getShape().contains(tp)).collect(Collectors.toSet()));
        return residualCache;
    }

    @Override
    public boolean contains(CanTessellate<TimetablePeriod> iCanTessellate) {
        return getContents().contains(iCanTessellate);
    }

    @Override
    public boolean excludes(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (!(iCanTessellate instanceof LessonCycle candidateLessonCycle)) return true;
        if (candidateLessonCycle.getNumPeriods() > getResidual().getSize()) return true;
        else return overlaps(candidateLessonCycle);
    }

    @Override
    public boolean couldInclude(CanTessellate<TimetablePeriod> iCanTessellate) {
        return !excludes(iCanTessellate);
    }

    public boolean overlaps(LessonCycle lessonCycle) {
        Set<TimetablePeriod> allPeriods = getAllPeriods();
        return lessonCycle.stream().anyMatch(allPeriods::contains);
    }

    @Override
    public boolean add(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (excludes(iCanTessellate)) return false;
        LessonCycle lessonCycle = (LessonCycle) iCanTessellate;
        boolean result = this.add(lessonCycle);
        if (result) residualCache = null;
        return result;
    }

    @Override
    public boolean remove(CanTessellate<TimetablePeriod> iCanTessellate) {
        if (iCanTessellate instanceof LessonCycle) {

            boolean remove = this.remove((LessonCycle) iCanTessellate);
            if (remove) residualCache = null;
            return remove;
        }
        else return false;
    }

public boolean remove(LessonCycle lessonCycle) {
        return lessonCycleSet.remove(lessonCycle);
    }

    @Override
    public Set<CanTessellate<TimetablePeriod>> getContents() {
        return new HashSet<>(lessonCycleSet);
    }

    @Override
    public List<CanTessellate<TimetablePeriod>> getOwnersOf(TimetablePeriod tessellationUnit) {
        return lessonCycleSet.stream()
                .filter(lessonCycle -> lessonCycle.stream()
                        .anyMatch(timetablePeriod -> timetablePeriod.equals(tessellationUnit)))
                .map(lessonCycle -> (CanTessellate<TimetablePeriod>) lessonCycle)
                .toList();
    }

    @Override
    public boolean checkResidualCache() {
        return residualCache!=null;
    }

    @Override
    public void clearCache() {
        residualCache = null;
    }

    @Override
    public Set<Domain<TimetablePeriod>> getDomains() {
        return this.domains == null ? new HashSet<>() : this.domains;
    }

    @Override
    public Set<Domain<TimetablePeriod>> getDomains(SubDomain<TimetablePeriod> subDomain) {
        return subDomain.getUnits().stream().map(unitToDomainSetMap::get).flatMap(Set::stream).collect(Collectors.toSet());
    }

    public void setDomains(Set<Domain<TimetablePeriod>> domains) {
        this.domains = domains;
    }

    public void addAll(Collection<LessonCycle> lessonCycles) {
        lessonCycles.forEach(this::add);
    }

    public boolean add(LessonCycle lessonCycle) {
        if (overlaps(lessonCycle)) return false;
        lessonCycleSet.add(lessonCycle);
        setDescription(lessonCycle.getCourse().getCurriculum().academicLevel().toString() + " #" + id);
        return true;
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

    public boolean assignSubDomain(SubDomain<TimetablePeriod> subDomain, Occupier<TimetablePeriod> occupier) {
        Set<Domain<TimetablePeriod>> currentDomains = getDomains();
        Set<SubDomain<TimetablePeriod>> subDomainSet = currentDomains.stream().flatMap(aDomain -> aDomain.getAllSubDomains().stream()).collect(Collectors.toSet());
        if (subDomainSet.contains(subDomain) && !subDomainOccupierMap.containsKey(subDomain)) {
            subDomainOccupierMap.put(subDomain, occupier);
            return true;
        }
        else return false;
    }
}
