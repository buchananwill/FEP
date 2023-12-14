package com.futuredyme.Data.HungarianAuction.WorkerElements;



import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Refactor the WorkerDomain to refer to Worker or type U, rather than U itself being the worker.
 * Use Domains in the WorkerPool to organise and limit the depth of allocation into any particular day.
 * U must stand for the CycleFactory, as in all the other instances. Change U to T?
 * */
public class WorkerDomain<T> {
    private static final AtomicInteger domainIDCounter = new AtomicInteger();

    private final int id;



    Map<Worker<T>, Set<WorkerGrouping<T>>> unitToSubDomainMap = new HashMap<>();


    private final Set<WorkerGrouping<T>> setOfWorkerGroupings = new HashSet<>();

    private final Set<Worker<T>> unitsInThisDomain;


    public WorkerDomain(Set<Worker<T>> unitsInThisDomain) {
        this.unitsInThisDomain = Set.copyOf(unitsInThisDomain);
        id = domainIDCounter.getAndIncrement();
    }



    public boolean addSubDomain(WorkerGrouping<T> tWorkerGrouping) {
        Set<Worker<T>> subDomainUnits = tWorkerGrouping.getWorkers();
        if (unitsInThisDomain.containsAll(subDomainUnits)) {
            setOfWorkerGroupings.add(tWorkerGrouping);
            subDomainUnits.forEach(
                    unit -> unitToSubDomainMap.computeIfAbsent(unit, k -> new HashSet<>())
                            .add(tWorkerGrouping)
            );
            return true;
        } else return false;
    }

    public Set<Worker<T>> workersInThisDomain() {
        return unitsInThisDomain;
    }

    public Set<WorkerGrouping<T>> getAllSubDomains() {
        return new HashSet<>(setOfWorkerGroupings);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkerDomain<?> domain)) return false;
        return id == domain.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Domain{" +
                "domainID=" + id +
                ", setOfSubDomains=" + setOfWorkerGroupings +
                '}';
    }



}
