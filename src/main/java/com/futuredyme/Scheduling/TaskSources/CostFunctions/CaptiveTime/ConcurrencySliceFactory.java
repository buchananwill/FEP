package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;
import org.jetbrains.annotations.Nullable;

import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class ConcurrencySliceFactory {

    public static List<ConcurrencySlice> create(List<CycleSlice> cycleSlices) {
        ArrayList<CycleSlice> cycleSliceSortedList = new ArrayList<>(cycleSlices);
        cycleSliceSortedList.sort(CycleSlice.comparator());
        List<ConcurrencySlice> concurrencySliceList = new ArrayList<>();
        Deque<CycleSlice> stack = new ArrayDeque<>();

        for (CycleSlice nextSlice : cycleSliceSortedList) {
            CycleSlice firstCycleSlice = stack.peekFirst();
            CycleSlice lastCycleSlice = stack.peekLast();
            if (stackIsCurrentlyEmpty(firstCycleSlice)) {
                stack.addLast(nextSlice);
            } else if (startTimesAreMatching(nextSlice, lastCycleSlice)) {
                stack.addLast(nextSlice);
            } else if (nextSliceOverlapsEntireStack(nextSlice, firstCycleSlice)){
                concurrencySliceList.add(freezeDequeAsRisingConcurrencySlice(new ArrayList<>(stack), nextSlice.getStartTime()));
                stack.addLast(nextSlice);
            } else {
                while (!stack.isEmpty() && !nextSliceOverlapsEntireStack(nextSlice, stack.peekFirst())) {
                    pollFirstWhileEndTimesMatchAndFreezeIntoConcurrencySlice(stack, concurrencySliceList);
                }
                stack.addLast(nextSlice);
            }
        }
        while (!stack.isEmpty()) {
            pollFirstWhileEndTimesMatchAndFreezeIntoConcurrencySlice(stack, concurrencySliceList);
        }
        return concurrencySliceList;
    }

    private static boolean stackIsCurrentlyEmpty(CycleSlice firstCycleSlice) {
        return firstCycleSlice == null;
    }

    private static boolean nextSliceOverlapsEntireStack(CycleSlice nextSlice, CycleSlice firstCycleSlice) {
        return nextSlice.overlaps(firstCycleSlice);
    }

    private static boolean startTimesAreMatching(CycleSlice nextSlice, CycleSlice lastCycleSlice) {
        return nextSlice.getStartTime().equals(lastCycleSlice.getStartTime());
    }

    private static void pollFirstWhileEndTimesMatchAndFreezeIntoConcurrencySlice(Deque<CycleSlice> stack, List<ConcurrencySlice> concurrencySliceList) {
        CycleSlice currSlice = stack.pollFirst();
        if (currSlice == null) throw new IllegalArgumentException("Cannot make slice from empty stack");
        LocalTime startTimeOfConcurrencySlice = !concurrencySliceList.isEmpty() ? concurrencySliceList.get(concurrencySliceList.size()-1).getEndTime() : currSlice.getStartTime();
        LocalTime endTimeOfConcurrencySlice = currSlice.getEndTime();
        int cycleDay = currSlice.getCycleDay();
        List<CycleSlice> slicesWithMatchingEndTimes = new ArrayList<>();
        CycleSlice prevSlice;
        while (currSlice != null) {
            slicesWithMatchingEndTimes.add(currSlice);
            prevSlice = currSlice;
            currSlice = nullIfDequeEmptyOrEndTimesNoLongerMatch(stack, prevSlice);
        }

        ConcurrencySliceAsList concurrencySliceAsList = new ConcurrencySliceAsList(slicesWithMatchingEndTimes, new GenericCycleSlice(startTimeOfConcurrencySlice, endTimeOfConcurrencySlice, cycleDay));
        concurrencySliceList.add(concurrencySliceAsList);
    }

    private static @Nullable CycleSlice nullIfDequeEmptyOrEndTimesNoLongerMatch(Deque<CycleSlice> stack, CycleSlice prevSlice) {
        return stack.isEmpty() || !stack.peekFirst().getEndTime().equals(prevSlice.getEndTime()) ? null : stack.pollFirst();
    }

    private static ConcurrencySliceAsList freezeDequeAsRisingConcurrencySlice(List<CycleSlice> stack, LocalTime startTime) {
        CycleSlice cycleSliceLast = stack.get(stack.size() - 1);
        return new ConcurrencySliceAsList(new ArrayList<>(stack), new GenericCycleSlice(cycleSliceLast.getStartTime(), startTime, cycleSliceLast.getCycleDay()));
    }

}
