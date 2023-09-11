package com.futuredyme.Data.Tessellation;

import com.futuredyme.Data.HungarianAuction.Elements.EntryToken;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;

import java.time.LocalTime;
import java.util.*;

public class AlertLevel<U> {
    private final Set<Domain<Worker<U>>> unusedDomains;
    private final Set<EntryToken<U>> unallocatedTokens;
    private final LocalTime alertTimeStamp;
    private final U alertOwner;
    private List<Set<Worker<U>>> thresholdLevels;

    public Set<Domain<Worker<U>>> getUnusedDomains() {
        return unusedDomains;
    }

    public int getDomainsRequired() {
        return unallocatedTokens.size();
    }

    public Set<EntryToken<U>> getUnallocatedTokens() {
        return unallocatedTokens;
    }

    public int getDomainSurplus() {
        return unusedDomains.size() - getDomainsRequired();
    }

    public LocalTime getAlertTimeStamp() {
        return alertTimeStamp;
    }

    public boolean hasTokenOfSize(int tokenSize) {
        return unallocatedTokens.stream().anyMatch(uEntryToken -> uEntryToken.size()==tokenSize);
    }

    public AlertLevel(Set<Domain<Worker<U>>> unusedDomains, Set<EntryToken<U>> unallocatedTokens, U alertOwner) {
        thresholdLevels = new ArrayList<>(Collections.nCopies(unallocatedTokens.size(), null));
        this.unusedDomains = unusedDomains;
        this.unallocatedTokens = unallocatedTokens;
        this.alertOwner = alertOwner;
        alertTimeStamp = LocalTime.now();
    }

    public U getAlertOwner() {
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

    public Comparator<Domain<Worker<U>>> getDomainResourceComparator(Set<Worker<U>> availableDomainWorkers) {
        return (domain1, domain2) -> {
            Set<Worker<U>> workers1 = domain1.unitsInThisDomain();
            workers1.retainAll(availableDomainWorkers);
            Set<Worker<U>> workers2 = domain2.unitsInThisDomain();
            workers2.retainAll(availableDomainWorkers);
            return workers1.size() - workers2.size();
        };
    }

    public void setThreshold(Set<Worker<U>> alertWorkers, int thresholdLevel) {
        if (thresholdLevel > 0) throw new IllegalArgumentException("Argument thresholdLevel must be <= 0 : " + this);
        int positiveThresholdLevel = thresholdLevel * -1;
        this.thresholdLevels.add(positiveThresholdLevel, alertWorkers);
    }

    public int checkThreshold(int numberOfAllocationEntrants) {
        for (int i = thresholdLevels.size()-1; i > 0; i--) {
            Set<Worker<U>> workers = thresholdLevels.get(i);
            if (workers==null) continue;
            if (workers.size() <= numberOfAllocationEntrants) return workers.size();
        }
        return 0;
    }

    public Map<Domain<Worker<U>>, Set<Worker<U>>> getProtectedDomainsMap(int threshold) {
        Map<Domain<Worker<U>>, Set<Worker<U>>> domainMap = new HashMap<>();
        for (int i = 0; i < threshold; i++) {
            Set<Worker<U>> workers = thresholdLevels.get(i);
            for (Domain<Worker<U>> domain:unusedDomains
                 ) {
                Set<Worker<U>> workerHashSet = new HashSet<>(workers);
                workerHashSet.retainAll(domain.unitsInThisDomain());
                if (!workerHashSet.isEmpty()) domainMap.computeIfAbsent(domain, k -> new HashSet<>()).addAll(workerHashSet);
            }
        }
        return domainMap;
    }
}
