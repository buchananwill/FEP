package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.School.RaisePriorityAllocation;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

/** SingleLayerCycleBox is the base case for the nested structure of LessonCycle allocation dependencies. 
 * SingleLayerCycleBox comprises the full set of all LessonCycles attended by subscribers to the box, i.e.
 * this box is a single layer slice through the organisation's scheduling structure.
 * */
public class SingleLayerCycleBox<P extends Person> extends AbstractCycleBox<P> {

    private P owner;

    public SingleLayerCycleBox(Set<Domain<Worker<CycleFactory>>> domains, RaisePriorityAllocation<CycleFactory> raisePriorityAllocation) {
        super(domains, raisePriorityAllocation);
        setDescription("Box " + id);
    }


    @Override
    public Set<Domain<Worker<CycleFactory>>> getDomainsWithAvailability() {
        HashSet<Domain<Worker<CycleFactory>>> domainAvailableHashSet = new HashSet<>();
        HashSet<Domain<Worker<CycleFactory>>> domainHashSetUnchecked = new HashSet<>(this.domains);
        Deque<SubDomain<Worker<CycleFactory>>> subDomains = new ArrayDeque<>(getSubDomains());
        while (!domainHashSetUnchecked.isEmpty() && !subDomains.isEmpty()) {
            SubDomain<Worker<CycleFactory>> nextSubdomain = subDomains.poll();
            if (nextSubdomain.getUnits().stream().noneMatch(unitToOccupierMap::containsKey)) {
                nextSubdomain.getUnits().forEach(timetablePeriod -> {
                    Set<Domain<Worker<CycleFactory>>> domainSet = unitToDomainSetMap.get(timetablePeriod);
                    domainAvailableHashSet.addAll(domainSet);
                    domainHashSetUnchecked.removeAll(domainSet);
                });
            }
        }
        return domainAvailableHashSet;
    }

    @Override @NotNull
    public Set<CanTessellate<Worker<CycleFactory>>> getContentsIncludingChildren() {
        return cyclesAtThisLevel.isEmpty() ? Set.of() : Collections.unmodifiableSet(cyclesAtThisLevel);
    }

    public P getOwner() {
        return owner;
    }

    public SingleLayerCycleBox<P> setOwner(P owner) {
        this.owner = owner;
        setDescription("Single Layer Box: " + owner.getFirstAndLastNames());
        return this;
    }

    public int getMinimumStudentVacancy() {
        int i = cyclesAtThisLevel.stream().map(tessellate -> (LessonCycle) tessellate).mapToInt(LessonCycle::getVacancies).min().orElse(0);
        return i;
    }

    public int countCyclesThisLevel() {
        return cyclesAtThisLevel.size();
    }

    public int countPeriods() {
        return getAllPeriods().size();
    }

private Set<TimetablePeriod> getAllPeriods() {
        return cyclesAtThisLevel.stream().map(CanTessellate::getShape).flatMap(Set::stream).map(worker -> (TimetablePeriod) worker).collect(Collectors.toSet());
    }

        @Override
    public int compareTo(@NotNull TessellationBox<Worker<CycleFactory>> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        int capacityComparison = this.getUnMappedUnitsFullHierarchy().size() - otherTessellationBox.getUnMappedUnitsFullHierarchy().size();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }

    @Override
    public void propagateNotifyDownwards() {
        notifyThisLevel();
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
        return getDescription();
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
    public Set<Domain<Worker<CycleFactory>>> getDomains() {
        return this.domains == null ? new HashSet<>() : this.domains;
    }

    public void setDomains(Set<Domain<Worker<CycleFactory>>> domains) {
        this.domains = domains;
    }

    public void addAll(Collection<LessonCycle> lessonCycles) {
        lessonCycles.forEach(this::add);
    }
}
