package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.*;
import com.futuredyme.Data.Tessellation.Observer;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/** SingleLayerCycleBox is the base case for the nested structure of LessonCycle allocation dependencies. 
 * SingleLayerCycleBox comprises the full set of all LessonCycles attended by subscribers to the box, i.e.
 * this box is a single layer slice through the organisation's scheduling structure.
 * */
public class SingleLayerCycleBox<P extends Person> extends AbstractCycleBox<P> {

    protected final Set<LessonCycle> lessonCycleSet = new HashSet<>();
    protected String description;
    protected Capacity<TimetablePeriod> periodCapacity;
    private Person owner;

    public SingleLayerCycleBox(PeriodCapacity periodCapacity, Set<Domain<TimetablePeriod>> domains) {
        super(domains);
        this.periodCapacity=periodCapacity;
        setDescription("Box " + id);
    }

    public SingleLayerCycleBox(PeriodCapacity periodCapacity) {
        super(new HashSet<>());
        this.periodCapacity = periodCapacity;
        setDescription("Box " + id);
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

    @Override @NotNull
    public Set<CanTessellate<TimetablePeriod>> getContentsIncludingChildren() {
        return lessonCycleSet.isEmpty() ? new HashSet<>() : new HashSet<>(lessonCycleSet);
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
    public int compareTo(@NotNull TessellationBox<TimetablePeriod> otherTessellationBox) {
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
}
