package com.futuredyme.Data.HungarianAuction.Elements;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class WorkerPool<T> {
    private final static AtomicInteger workerPoolCounter = new AtomicInteger(0);

    private final int poolId;
    private final Set<Worker<T>> availableWorkers;

    private final Set<WorkerGrouping<T>> validWorkerGroupings = new HashSet<>();

    private final Set<Worker<T>> assignedWorkers;
    private Set<WorkerDomain<T>> domains;

    public WorkerPool(Set<? extends Worker<T>> availableWorkers) {
        this.availableWorkers = new HashSet<>(availableWorkers);
        assignedWorkers = new HashSet<>();
        poolId = workerPoolCounter.incrementAndGet();
    }

    public boolean assignWorker(Worker<T> worker) {
        if (availableWorkers.remove(worker)) {
            assignedWorkers.add(worker);
            return true;
        } else {
            throw new IllegalStateException("Cannot assign " + worker + " - wasn't available.");
        }
    }

    public int countAvailableWorkerGroupings(int groupingSize) {

        return availableWorkers.size();
    }


    public Set<WorkerGrouping<T>> getAvailableWorkerGroupings(int groupingSize) {

        HashSet<WorkerGrouping<T>> validWorkerGroupings = new HashSet<>(this.validWorkerGroupings.stream()
                .filter(tWorkerGrouping -> tWorkerGrouping.getSize() == groupingSize)
                .toList()
        );

        HashSet<WorkerGrouping<T>> availableWorkerGroupings = new HashSet<>();

        for (WorkerGrouping<T> grouping: validWorkerGroupings) {
            boolean addThisGrouping = true;
            for (Worker<T> worker:grouping.getWorkers()
                 ) {
                if (!availableWorkers.contains(worker)) {
                    addThisGrouping = false;
                    break;
                }
            }
                if (addThisGrouping) availableWorkerGroupings.add(grouping);
        }
        return availableWorkerGroupings;

    }

    public Map<WorkerDomain<T>, Set<WorkerGrouping<T>>> getAvailableWorkerGroupings(int groupingSize, int minimumDomainNumber, Set<WorkerDomain<T>> feasibleDomains) {
        Set<WorkerGrouping<T>> availableWorkerGroupings = getAvailableWorkerGroupings(groupingSize);

        // Map feasible domains to their available workerGrouping.
        Map<WorkerDomain<T>, Set<WorkerGrouping<T>>> availableWorkersByDomain = domains.stream().filter(feasibleDomains::contains)
                .collect(Collectors.toMap(
                domain -> domain,
                domain -> {
                    Set<WorkerGrouping<T>> workerSet = new HashSet<>(domain.getAllSubDomains());
                    workerSet.retainAll(availableWorkerGroupings);
                    return workerSet;
                }
        ));

        Map<WorkerDomain<T>, Set<WorkerGrouping<T>>> workerDomainSetMap = new HashMap<>();

        while(workerDomainSetMap.size() < minimumDomainNumber) {
            int mostDomainAvailability = availableWorkersByDomain.values().stream().map(Set::size).max(Comparator.naturalOrder()).orElse(0);
            if (mostDomainAvailability==0) {
                return null;
            }

            Set<WorkerDomain<T>> workerDomains = new HashSet<>(availableWorkersByDomain.keySet());
            for (WorkerDomain<T> domain: workerDomains
                 ) {
                Set<WorkerGrouping<T>> workerGroupings = availableWorkersByDomain.get(domain);
                if (workerGroupings.size()==mostDomainAvailability) {
                    workerDomainSetMap.put(domain, workerGroupings);
                    availableWorkersByDomain.remove(domain);
                }
            }
        }

        return workerDomainSetMap;

    }

    public void assignAll(List<WorkerGrouping<T>> assignedWorkers) {
        assignedWorkers.stream()
                .flatMap(workerGrouping -> workerGrouping.getWorkers().stream())
                .forEach(this::assignWorker);
    }

    public void unassignWorker(Worker<T> worker) {
        assignedWorkers.remove(worker);
        availableWorkers.add(worker);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkerPool<?> that = (WorkerPool<?>) o;
        return poolId == that.getPoolId();
    }

    private int getPoolId() {
        return poolId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(poolId);
    }

    public boolean addValidWorkerGroupings(Set<WorkerGrouping<T>> lessonTimeWorkers) {
        return validWorkerGroupings.addAll(lessonTimeWorkers);
    }

    public void setDomains(Set<WorkerDomain<T>> tessellationBoxDomains) {
        this.domains = tessellationBoxDomains;
        addValidWorkerGroupings(tessellationBoxDomains.stream()
                .map(WorkerDomain::getAllSubDomains)
                .flatMap(Set::stream)
                .collect(Collectors.toSet()));
    }

    public void resetWorkerAvailability() {
        availableWorkers.addAll(assignedWorkers);
        assignedWorkers.clear();
    }


    public int countAvailableWorkers() {
        return availableWorkers.size();
    }
}
