package com.futuredyme.Data.Tessellation;

import com.futuredyme.Data.HungarianAuction.Elements.EntryToken;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerDomain;

import java.time.LocalTime;
import java.util.*;

public class AlertLevel<T> {
    private final Set<WorkerDomain<T>> unusedWorkerDomains;
    private final Set<EntryToken<T>> unallocatedTokens;
    private final LocalTime alertTimeStamp;
    private final T alertOwner;
    private List<Set<Worker<T>>> thresholdLevels;

    public Set<WorkerDomain<T>> getUnusedDomains() {
        return unusedWorkerDomains;
    }

    public int getDomainsRequired() {
        return unallocatedTokens.size();
    }

    public Set<EntryToken<T>> getUnallocatedTokens() {
        return unallocatedTokens;
    }

    public int getDomainSurplus() {
        return unusedWorkerDomains.size() - getDomainsRequired();
    }

    public LocalTime getAlertTimeStamp() {
        return alertTimeStamp;
    }

    public boolean hasTokenOfSize(int tokenSize) {
        return unallocatedTokens.stream().anyMatch(uEntryToken -> uEntryToken.size()==tokenSize);
    }

    public AlertLevel(Set<WorkerDomain<T>> unusedWorkerDomains, Set<EntryToken<T>> unallocatedTokens, T alertOwner) {
        thresholdLevels = new ArrayList<>(Collections.nCopies(unallocatedTokens.size()+1, null));
        this.unusedWorkerDomains = unusedWorkerDomains;
        this.unallocatedTokens = unallocatedTokens;
        this.alertOwner = alertOwner;
        alertTimeStamp = LocalTime.now();
    }

    public T getAlertOwner() {
        return alertOwner;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AlertLevel<?> that)) return false;
        return Objects.equals(alertTimeStamp, that.alertTimeStamp) && Objects.equals(alertOwner, that.alertOwner);
    }

    @Override
    public int hashCode() {
        return Objects.hash(alertTimeStamp, alertOwner);
    }

    public Comparator<WorkerDomain<T>> getDomainResourceComparator(Set<Worker<T>> availableDomainWorkers) {
        return (domain1, domain2) -> {
            Set<Worker<T>> workers1 = new HashSet<>(domain1.workersInThisDomain());
            workers1.retainAll(availableDomainWorkers);
            Set<Worker<T>> workers2 = new HashSet<>(domain2.workersInThisDomain());
            workers2.retainAll(availableDomainWorkers);
            return workers1.size() - workers2.size();
        };
    }

    public void setThreshold(Set<Worker<T>> alertWorkers, int thresholdLevel) {
        if (thresholdLevel > 0) throw new IllegalArgumentException("Argument thresholdLevel must be < 0 : " + this);
        int positiveThresholdLevel = thresholdLevel * -1;
        this.thresholdLevels.add(positiveThresholdLevel, alertWorkers);
    }

    public int checkThreshold(int numberOfAllocationEntrants) {
        for (int i = thresholdLevels.size()-1; i > 0; i--) {
            Set<Worker<T>> workers = thresholdLevels.get(i);
            if (workers==null) continue;
            if (workers.size() <= numberOfAllocationEntrants) return i;
        }
        return 0;
    }

    public Map<WorkerDomain<T>, Set<Worker<T>>> getProtectedDomainsMap(int threshold) {
        Map<WorkerDomain<T>, Set<Worker<T>>> domainMap = new HashMap<>();
        for (int i = 1; i <= threshold; i++) {
            Set<Worker<T>> workers = thresholdLevels.get(i);
            if (workers == null || workers.isEmpty()) continue;
            for (WorkerDomain<T> workerDomain : unusedWorkerDomains
                 ) {
                Set<Worker<T>> workerHashSet = new HashSet<>(workers);
                workerHashSet.retainAll(workerDomain.workersInThisDomain());
                if (!workerHashSet.isEmpty()) domainMap.computeIfAbsent(workerDomain, k -> new HashSet<>()).addAll(workerHashSet);
            }
        }
        return domainMap;
    }
}
