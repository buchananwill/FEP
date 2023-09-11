package com.futuredyme.Data.Tessellation;



import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.Scheduling.LessonTime;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/** The rule of a tessellation domain is: one item per owner of items.
 *  Currently, LessonCycles know about domains, but tessellation boxes need to.
 *  The box needs to own the domain, not the cycle.
 * */
public class Domain<U extends Comparable<U>> {
    private static final AtomicInteger domainIDCounter = new AtomicInteger();

    private final int domainID;



    Map<U, Set<SubDomain<U>>> unitToSubDomainMap = new HashMap<>();


    private final Set<SubDomain<U>> setOfSubDomains = new HashSet<>();

    private final Set<U> unitsInThisDomain;


    public Domain(Set<U> unitsInThisDomain) {
        this.unitsInThisDomain = unitsInThisDomain;
        domainID = domainIDCounter.getAndIncrement();
    }

    public static Set<WorkerGrouping<CycleFactory>> getRemainingWorkerGroupings(Integer integer, Domain<Worker<CycleFactory>> workerDomain, Set<Worker<CycleFactory>> unMappedUnits) {
        Set<SubDomain<Worker<CycleFactory>>> subDomains = workerDomain.getAllSubDomains().stream().filter(workerSubDomain -> workerSubDomain.getSize() == integer).collect(Collectors.toSet());
        unMappedUnits.retainAll(workerDomain.unitsInThisDomain());
                subDomains.removeIf(workerSubDomain -> !unMappedUnits.containsAll(workerSubDomain.getUnits()));
                return subDomains.stream().map(subDomain -> (LessonTime) subDomain).map(lessonTime -> (WorkerGrouping<CycleFactory>) lessonTime).collect(Collectors.toSet());
    }

    public boolean addSubDomain(SubDomain<U> uSubDomain) {
        Set<U> subDomainUnits = uSubDomain.getUnits();
        if (unitsInThisDomain.containsAll(subDomainUnits)) {
            setOfSubDomains.add(uSubDomain);
            subDomainUnits.forEach(
                    unit -> unitToSubDomainMap.computeIfAbsent(unit, k -> new HashSet<>())
                            .add(uSubDomain)
            );
            return true;
        } else return false;
    }

    public Set<U> unitsInThisDomain() {
        return new HashSet<>(unitsInThisDomain);
    }

    public Set<SubDomain<U>> getAllSubDomains() {
        return new HashSet<>(setOfSubDomains);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Domain<?> domain)) return false;
        return domainID == domain.domainID;
    }

    @Override
    public int hashCode() {
        return Objects.hash(domainID);
    }

    @Override
    public String toString() {
        return "Domain{" +
                "domainID=" + domainID +
                ", setOfSubDomains=" + setOfSubDomains +
                '}';
    }

    public U firstUnit() {
        return this.unitsInThisDomain.stream().sorted(Comparator.naturalOrder()).toList().get(0);
    }


}
