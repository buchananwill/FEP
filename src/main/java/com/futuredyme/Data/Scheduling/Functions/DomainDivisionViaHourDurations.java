package com.futuredyme.Data.Scheduling.Functions;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerDomain;
import com.futuredyme.Data.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Scheduling.Models.CycleTimeSpan;

import java.time.Duration;
import java.util.*;

/**
 * Takes the minimum inter event duration, and divides the timetable up into domains.
 * Results in two kinds of allocation locations:
 * 1. Intra-domain exclusion.
 * - A location that only blocks other event allocations within a single domain.
 * 2. Cross domain exclusion.
 * - A location that straddle two domains and blocks parts of each.
 */
public class DomainDivisionViaHourDurations {
    public static Set<WorkerDomain<CycleFactory>> calculateDomains(
            TimetableQuery timetableQuery,
            Set<CycleTimeSpan> cycleTimeSpans,
            Duration minimumInterEventDuration) {
        // 1. Make a PriorityQueue.
        PriorityQueue<CycleTimeSpan> periodPriorityQueue = new PriorityQueue<>(cycleTimeSpans);
        // 2. Make a set containing the first TimetablePeriod.
        Deque<CycleTimeSpan> domainedPeriodDeque = new ArrayDeque<>();

        Set<WorkerDomain<CycleFactory>> workerDomainSet = new HashSet<>();
        Set<Worker<CycleFactory>> currentSet = new HashSet<>();

        while (!periodPriorityQueue.isEmpty()) {
            CycleTimeSpan centralMemberOfSet = periodPriorityQueue.poll();
            domainedPeriodDeque.push(centralMemberOfSet);
            currentSet.add(centralMemberOfSet);
            boolean checkBackwards = true;
            // 5. Check back through the most recently added elements, until we find one that doesn't belong in the new set.
            while (checkBackwards && !domainedPeriodDeque.isEmpty()) {
                CycleTimeSpan previousPeriod = domainedPeriodDeque.poll();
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
                CycleTimeSpan nextPeriod = periodPriorityQueue.poll();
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
            workerDomainSet.add(new WorkerDomain<>(currentSet));
            currentSet = new HashSet<>();
        }
        // 7. Iterate 3-6.
        return workerDomainSet;
    }

}
