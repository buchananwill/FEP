package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;
import org.jetbrains.annotations.Nullable;

import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;

public class ConcurrencySliceFactory implements Function<List<? extends CycleSlice>, List<ConcurrencySlice>> {

    private final LinkedList<CycleSlice> linkedList = new LinkedList<>();
    private final Queue<CycleSlice> queue = new PriorityQueue<>(getPrioritizeOnEarliestEnding());

    private LocalTime earliestEnd = null;
    private int earliestEndCounter = 0;
    private LocalTime latestStart = null;
    private int latestStartCounter = 0;


    private static Comparator<CycleSlice> getPrioritizeOnEarliestEnding() {
        return Comparator.comparing(CycleSlice::getEndTime);
    }

    private static boolean endTimeOfFirstItemInQueueMatchesEndTimeOfPreviousItem(Queue<CycleSlice> queue, CycleSlice prevSlice) {
        return Optional.ofNullable(queue.peek()).map(CycleSlice::getEndTime).map(localTime -> localTime.equals(prevSlice.getEndTime())).orElse(false);
    }

    public List<ConcurrencySlice> apply(List<? extends CycleSlice> cycleSlices) {
        linkedList.clear();
        queue.clear();
        ArrayList<CycleSlice> cycleSliceSortedList = new ArrayList<>(cycleSlices);
        cycleSliceSortedList.sort(CaptiveTimeOutliersFactory.comparator());
        List<ConcurrencySlice> concurrencySliceList = new ArrayList<>();

        CycleSlice previousSlice = null;
        for (CycleSlice nextSlice : cycleSliceSortedList) {

            if (queue.isEmpty() || previousSlice == null) {
                addToQueue(nextSlice);
            } else if (startTimesAreMatching(nextSlice, previousSlice)) {
                addToQueue(nextSlice);
            } else if (nextSliceOverlapsEntireStack(nextSlice)) {
                concurrencySliceList.add(freezeStackAsRisingConcurrencySlice(nextSlice.getStartTime()));
                addToQueue(nextSlice);
            } else {
                while (!linkedList.isEmpty() && !nextSliceOverlapsEntireStack(nextSlice)) {
                    pollFirstWhileEndTimesMatchAndFreezeIntoConcurrencySlice(concurrencySliceList);
                }
                addToQueue(nextSlice);
            }
            previousSlice = nextSlice;
        }
        while (!linkedList.isEmpty()) {
            pollFirstWhileEndTimesMatchAndFreezeIntoConcurrencySlice(concurrencySliceList);
        }
        return concurrencySliceList;
    }

    private void addToQueue(CycleSlice nextSlice) {
        queue.add(nextSlice);
        linkedList.addLast(nextSlice);
        updateNarrowestSlice(nextSlice);
    }

    private void updateNarrowestSlice(CycleSlice nextSlice) {
        updateLatestStart(nextSlice);
        updateEarliestEnd(nextSlice);
    }

    private void updateEarliestEnd(CycleSlice nextSlice) {
        if (earliestEnd == null || nextSlice.getEndTime().isBefore(earliestEnd)) {
            earliestEndCounter = 1;
            earliestEnd = nextSlice.getEndTime();
        } else if (nextSlice.getEndTime().equals(earliestEnd)) {
            earliestEndCounter++;
        }
    }

    private void updateLatestStart(CycleSlice nextSlice) {
        if (latestStart == null || nextSlice.getStartTime().isAfter(latestStart)) {
            latestStartCounter = 1;
            latestStart = nextSlice.getStartTime();
        } else if (nextSlice.getStartTime().equals(latestStart)) {
            latestStartCounter++;
        }
    }

    private static boolean startTimesAreMatching(CycleSlice nextSlice, CycleSlice lastCycleSlice) {
        return nextSlice.getStartTime().equals(lastCycleSlice.getStartTime());
    }

    private boolean nextSliceOverlapsEntireStack(CycleSlice nextSlice) {
        if (earliestEnd == null || latestStart == null) return false;
        boolean startsBeforeEarliestEnd = nextSlice.getStartTime().isBefore(earliestEnd);
        boolean endsAfterLatestStart = nextSlice.getEndTime().isAfter(latestStart);
        return startsBeforeEarliestEnd && endsAfterLatestStart;
    }

    private void pollFirstWhileEndTimesMatchAndFreezeIntoConcurrencySlice(List<ConcurrencySlice> concurrencySliceList) {
        List<CycleSlice> slicesThatOverlap = new ArrayList<>(linkedList);
        CycleSlice pollFirst = removeSliceAtHeadOfQueue();
        CycleSlice peekLastOrPollFirst = queue.isEmpty() ? pollFirst : linkedList.peekLast();
        if (pollFirst == null || peekLastOrPollFirst == null) throw new IllegalArgumentException("Cannot make slice from empty stack");
        LocalTime endTimeOfConcurrencySlice = pollFirst.getEndTime();
        LocalTime startTimeOfConcurrencySlice = peekLastOrPollFirst.getStartTime();
        int cycleDay = pollFirst.getCycleDay();
        CycleSlice prevSlice;
        ConcurrencySliceAsList concurrencySliceAsList = new ConcurrencySliceAsList(slicesThatOverlap, new GenericCycleSlice(startTimeOfConcurrencySlice, endTimeOfConcurrencySlice, cycleDay));
        concurrencySliceList.add(concurrencySliceAsList);
        while (pollFirst != null) {
            prevSlice = pollFirst;
            pollFirst = nullIfDequeEmptyOrEndTimesNoLongerMatch(queue, prevSlice);
        }

    }

    private CycleSlice removeSliceAtHeadOfQueue() {
        CycleSlice pollFirst = queue.remove();
        linkedList.remove(pollFirst);
        updateNarrowestSliceOutgoing(pollFirst);
        return pollFirst;
    }

    private void updateNarrowestSliceOutgoing(CycleSlice pollFirst) {
        updateEarliestEndOutgoing();
        updateLatestStartOutgoing(pollFirst);
    }

    private void updateEarliestEndOutgoing() {
        earliestEndCounter--;
        if (earliestEndCounter == 0) {
            if (queue.isEmpty()) {
                earliestEnd = null;
            } else {
                earliestEnd = queue.peek().getEndTime();
                ArrayList<CycleSlice> slices = new ArrayList<>(queue);
                for (CycleSlice slice : slices) {
                    if (slice.getEndTime().equals(earliestEnd)) {
                        earliestEndCounter++;
                    } else {
                        break;
                    }
                }

            }

        }
    }

    private void updateLatestStartOutgoing(CycleSlice nextSlice) {
        if (nextSlice.getStartTime().equals(latestStart)) {
            latestStartCounter--;
            if (latestStartCounter == 0) {
                latestStart = linkedList.isEmpty() ? null : linkedList.get(0).getStartTime();
            }
        }
    }

    private @Nullable CycleSlice nullIfDequeEmptyOrEndTimesNoLongerMatch(Queue<CycleSlice> stack, CycleSlice prevSlice) {
        boolean nullConditions =
                stack.isEmpty() ||
                        !endTimeOfFirstItemInQueueMatchesEndTimeOfPreviousItem(stack, prevSlice);
        if (nullConditions)
            return null;
        else return removeSliceAtHeadOfQueue();
    }

    private ConcurrencySliceAsList freezeStackAsRisingConcurrencySlice(LocalTime startTime) {
        CycleSlice cycleSliceLast = linkedList.getLast();
        return new ConcurrencySliceAsList(new ArrayList<>(linkedList), new GenericCycleSlice(cycleSliceLast.getStartTime(), startTime, cycleSliceLast.getCycleDay()));
    }

}
