package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.School.RaisePriorityAllocation;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.*;
import com.futuredyme.Sandbox.YearGroup;
import com.futuredyme.Utils.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** SingleLayerCycleBox is the base case for the nested structure of LessonCycle allocation dependencies. 
 * SingleLayerCycleBox comprises the full set of all LessonCycles attended by subscribers to the box, i.e.
 * this box is a single layer slice through the organisation's scheduling structure.
 * */
public class SingleLayerCycleBox<P extends Person> extends AbstractCycleBox<P> {

    Map<CanTessellate<CycleFactory>, CanTessellate<CycleFactory>> overrideMap = new HashMap<>();

    private P owner;

    public SingleLayerCycleBox(Set<WorkerDomain<CycleFactory>> workerDomains, RaisePriorityAllocation<CycleFactory> raisePriorityAllocation) {
        super(workerDomains, raisePriorityAllocation);
        setDescription("Box " + id);
    }


    @Override
    public Set<WorkerDomain<CycleFactory>> getDomainsWithAvailability() {
        HashSet<WorkerDomain<CycleFactory>> workerDomainAvailableHashSet = new HashSet<>();
        HashSet<WorkerDomain<CycleFactory>> workerDomainHashSetUnchecked = new HashSet<>(this.workerDomains);
        Deque<WorkerGrouping<CycleFactory>> workerGroupings = new ArrayDeque<>(getWorkerGroupings());
        while (!workerDomainHashSetUnchecked.isEmpty() && !workerGroupings.isEmpty()) {
            WorkerGrouping<CycleFactory> nextSubdomain = workerGroupings.poll();
            if (nextSubdomain.getWorkerUnits().stream().noneMatch(workerToOccupierMap::containsKey)) {
                nextSubdomain.getWorkerUnits().forEach(timetablePeriod -> {
                    Set<WorkerDomain<CycleFactory>> workerDomainSet = workerToDomainSetMap.get(timetablePeriod);
                    workerDomainAvailableHashSet.addAll(workerDomainSet);
                    workerDomainHashSetUnchecked.removeAll(workerDomainSet);
                });
            }
        }
        return workerDomainAvailableHashSet;
    }

    @Override @NotNull
    public Set<CanTessellate<CycleFactory>> getContentsIncludingChildren() {
        return cyclesAtThisLevel.isEmpty() ? Set.of() : Collections.unmodifiableSet(cyclesAtThisLevel);
    }

    public P getOwner() {
        return owner;
    }

    public SingleLayerCycleBox<P> setOwner(P owner) {
        this.owner = owner;
        setDescription("Single Layer Box: " + owner.getFirstAndLastNames());
        if (owner instanceof Student studentOwner) {
            String currentDescription = getDescription();
            String yearGroupDescription = StringUtils.toTitleCase(studentOwner.getCurrentYearGroup().toString());
            setDescription(currentDescription + " " + yearGroupDescription);
        }
        return this;
    }

    @Override
    public boolean add(CanTessellate<CycleFactory> canTessellate) {

        // Single Layer Cycle Box allows Tessellations to override existing entries, such as carousels.
        // This may call for a more nuanced architecture that separates the dynamic process of allocation, and the static outcome of enrollment.
        if (excludes(canTessellate)) {
            Set<Worker<CycleFactory>> shape = canTessellate.getShape();
            Map<CanTessellate<CycleFactory>, Set<Worker<CycleFactory>>> collect = getContentsIncludingParents().stream()
                    .collect(Collectors.toMap(
                            Function.identity(),
                            CanTessellate::getShape));
            Map<Worker<CycleFactory>, CanTessellate<CycleFactory>> workerToOverridenCycleMap = new HashMap<>();
            collect.forEach((cycle, workerSet) -> workerSet.forEach(nextWorker -> workerToOverridenCycleMap.put(nextWorker, cycle)));
            shape.stream().filter(workerToOverridenCycleMap::containsKey).forEach(worker -> overrideMap.put(canTessellate, workerToOverridenCycleMap.get(worker)));
            cyclesAtThisLevel.add(canTessellate);
            return true;
        } else
            return super.add(canTessellate);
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
    public int compareTo(@NotNull TessellationBox<CycleFactory> otherTessellationBox) {
        if (this.equals(otherTessellationBox)) return 0;
        /*
        if (otherTessellationBox instanceof SingleLayerCycleBox<P> studentSingleLayerCycleBox && this.owner instanceof Student student) {
            YearGroup currentYearGroup = student.getCurrentYearGroup();
            Student otherStudent = (Student) studentSingleLayerCycleBox.owner;
            YearGroup otherYearGroup = otherStudent.getCurrentYearGroup();
            if (currentYearGroup.equals(otherYearGroup)) return student.getLastName().compareTo(otherStudent.getLastName());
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

    public void addAll(Collection<LessonCycle> lessonCycles) {
        lessonCycles.forEach(this::add);
    }
}
