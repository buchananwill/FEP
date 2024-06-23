package com.futuredyme.EducationScheduling.Build.Boxes;

import com.futuredyme.EducationScheduling.Cache.TimetableQuery;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorker;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Takes the minimum inter event duration, and divides the timetable up into domains.
 * Results in two kinds of allocation locations:
 * 1. Intra-domain exclusion.
 * - A location that only blocks other event allocations within a single domain.
 * 2. Cross domain exclusion.
 * - A location that straddle two domains and blocks parts of each.
 */
public class DomainDivisionViaHourDurations {
    public static Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> calculateDomains(
            TimetableQuery timetableQuery,
            Set<CycleSubspan> cycleSubspans,
            Duration minimumInterEventDuration) {
        // 1. Make a PriorityQueue.
        PriorityQueue<CycleSubspan> periodPriorityQueue = new PriorityQueue<>(cycleSubspans);
        // 2. Make a set containing the first TimetablePeriod.
        Deque<CycleSubspan> domainedPeriodDeque = new ArrayDeque<>();

        Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomainSet = new HashSet<>();
        Set<CycleSubspan> currentSet = new HashSet<>();

        while (!periodPriorityQueue.isEmpty()) {
            CycleSubspan centralMemberOfSet = periodPriorityQueue.poll();
            domainedPeriodDeque.push(centralMemberOfSet);
            currentSet.add(centralMemberOfSet);
            boolean checkBackwards = true;
            // 5. Check back through the most recently added elements, until we find one that doesn't belong in the new set.
            while (checkBackwards && !domainedPeriodDeque.isEmpty()) {
                CycleSubspan previousPeriod = domainedPeriodDeque.poll();
                if (timetableQuery.proximityViolation(centralMemberOfSet, previousPeriod, minimumInterEventDuration)) {
                    currentSet.add(previousPeriod);
                } else {
                    // 6. Then continue with the main queue.
                    checkBackwards = false;
                }
            }
            boolean checkForwards = true;
            while (checkForwards && !periodPriorityQueue.isEmpty()) {
                // 3. Add elements from the deque, but store the added elements in a deque.
                CycleSubspan nextPeriod = periodPriorityQueue.poll();
                if (timetableQuery.proximityViolation(centralMemberOfSet, nextPeriod, minimumInterEventDuration)) {
                    currentSet.add(nextPeriod);
                    domainedPeriodDeque.push(nextPeriod);
                } else {
                    // 4. When we encounter the first one that doesn't belong to this domain, start a new set.
                    if (!periodPriorityQueue.isEmpty()) {
                        periodPriorityQueue.offer(nextPeriod);
                    }
                    checkForwards = false;
                }
            }
            workerDomainSet.add(new WorkerDomain<>(currentSet.stream().map(CycleWorker::new).collect(Collectors.toSet())));
            currentSet = new HashSet<>();
        }
        // 7. Iterate 3-6.
        return workerDomainSet;
    }

}
