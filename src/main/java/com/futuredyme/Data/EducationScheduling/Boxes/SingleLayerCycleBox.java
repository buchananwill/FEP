package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorkerGrouping;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Data.Tessellation.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** SingleLayerCycleBox is the base case for the nested structure of LessonCycle allocation dependencies. 
 * SingleLayerCycleBox comprises the full set of all LessonCycles attended by subscribers to the box, i.e.
 * this box is a single layer slice through the organisation's scheduling structure.
 * */
public class SingleLayerCycleBox extends AbstractCycleBox {

    Map<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>, CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> overrideMap = new HashMap<>();

    public SingleLayerCycleBox(Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomains) {
        super(workerDomains);
        setDescription("Box " + id);
    }


    @Override
    public Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> getDomainsWithAvailability() {
        HashSet<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomainAvailableHashSet = new HashSet<>();
        HashSet<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomainHashSetUnchecked = new HashSet<>(this.workerDomains);
        Deque<WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping>> workerGroupings = new ArrayDeque<>(getWorkerGroupings());
        while (!workerDomainHashSetUnchecked.isEmpty() && !workerGroupings.isEmpty()) {
            WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> nextSubdomain = workerGroupings.poll();
            if (nextSubdomain.getWorkers().stream().noneMatch(workerToOccupierMap::containsKey)) {
                nextSubdomain.getWorkers().forEach(timetablePeriod -> {
                    Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomainSet = workerToDomainSetMap.get(timetablePeriod);
                    workerDomainAvailableHashSet.addAll(workerDomainSet);
                    workerDomainHashSetUnchecked.removeAll(workerDomainSet);
                });
            }
        }
        return workerDomainAvailableHashSet;
    }

    @Override @NotNull
    public Set<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> getContentsIncludingChildren() {
        return cyclesAtThisLevel.isEmpty() ? Set.of() : Collections.unmodifiableSet(cyclesAtThisLevel);
    }

    public ServicePartyRole getOwner() {
        return owner;
    }

    public SingleLayerCycleBox setOwner(UserPartyRole owner) {
        this.owner = owner;
        setDescription("Single Layer Box: " + owner.getPartyAssignedToRole().getId());
        return this;
    }

    @Override
    public boolean add(CanTessellate<CycleFactory, CycleFactoryWorkerGrouping> canTessellate) {

        // Single Layer Cycle Box allows Tessellations to override existing entries, such as carousels.
        // This may call for a more nuanced architecture that separates the dynamic process of allocation, and the static outcome of enrollment.
        if (excludes(canTessellate)) {
            Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> shape = canTessellate.getShape();
            Map<CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>, Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>>> collect = getContentsIncludingParents().stream()
                    .collect(Collectors.toMap(
                            Function.identity(),
                            CanTessellate::getShape));
            Map<Worker<CycleFactory, CycleFactoryWorkerGrouping>, CanTessellate<CycleFactory, CycleFactoryWorkerGrouping>> workerToOverridenCycleMap = new HashMap<>();
            collect.forEach((cycle, workerSet) -> workerSet.forEach(nextWorker -> workerToOverridenCycleMap.put(nextWorker, cycle)));
            shape.stream().filter(workerToOverridenCycleMap::containsKey).forEach(worker -> overrideMap.put(canTessellate, workerToOverridenCycleMap.get(worker)));
            cyclesAtThisLevel.add(canTessellate);
            return true;
        } else
            return super.add(canTessellate);
    }

    @Override
    public int compareTo(@NotNull TessellationBox<CycleFactory, CycleFactoryWorkerGrouping> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        /*
        if (otherTessellationBox instanceof SingleLayerCycleBox<P> personSingleLayerCycleBox && this.owner instanceof Person person) {
            YearGroup currentYearGroup = person.getCurrentYearGroup();
            Person otherPerson = (Person) personSingleLayerCycleBox.owner;
            YearGroup otherYearGroup = otherPerson.getCurrentYearGroup();
            if (currentYearGroup.equals(otherYearGroup)) return person.getLastName().compareTo(otherPerson.getLastName());
            else return currentYearGroup.compareTo(otherYearGroup);
        }
        */
        int capacityComparison = this.getUnMappedWorkersFullHierarchy().size() - otherTessellationBox.getUnMappedWorkersFullHierarchy().size();
        return capacityComparison == 0 ? this.hashCode() - otherTessellationBox.hashCode() : capacityComparison;
    }

    @Override
    public void propagateNotifyDownwards() {
        notifyThisLevel();
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.getId());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof SingleLayerCycleBox otherCycleSet)) return false;
        return id == otherCycleSet.getId();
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

    public void addAll(Collection<ServiceProductCycle> serviceProductCycles) {
        serviceProductCycles.forEach(this::add);
    }
}
