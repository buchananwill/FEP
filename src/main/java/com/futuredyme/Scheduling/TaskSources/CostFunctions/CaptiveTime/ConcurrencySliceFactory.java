package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.*;

public class ConcurrencySliceFactory {

    public List<ConcurrencySlice> create(List<CycleSlice> cycleSlices) {
        ArrayList<CycleSlice> cycleSliceSortedList = new ArrayList<>(cycleSlices);
        cycleSliceSortedList.sort(CycleSlice.comparator());
        List<ConcurrencySlice> concurrencySliceList = new ArrayList<>();
        Deque<CycleSlice> stack = new ArrayDeque<>();

        for (CycleSlice nextSlice : cycleSliceSortedList) {
            CycleSlice firstCycleSlice = stack.peekFirst();
            CycleSlice lastCycleSlice = stack.peekLast();
            if (firstCycleSlice == null) {
                stack.addLast(nextSlice);
            } else if (nextSlice.getStartTime().equals(lastCycleSlice.getStartTime())) {
                stack.addLast(nextSlice);
            } else if (nextSlice.overlaps(firstCycleSlice)){
                concurrencySliceList.add(freezeDequeAsRisingConcurrencySlice(new ArrayList<>(stack), nextSlice.getStartTime()));
                stack.addLast(nextSlice);
            } else {
                while (!stack.isEmpty() && !nextSlice.overlaps(stack.peekFirst())) {
                    pollFirstWithMatchingEndTimesAndFreezeIntoConcurrencySlice(stack, concurrencySliceList);
                }
                stack.addLast(nextSlice);
            }
        }
        while (!stack.isEmpty()) {
            pollFirstWithMatchingEndTimesAndFreezeIntoConcurrencySlice(stack, concurrencySliceList);
        }
        return concurrencySliceList;
    }

    private void pollFirstWithMatchingEndTimesAndFreezeIntoConcurrencySlice(Deque<CycleSlice> stack, List<ConcurrencySlice> concurrencySliceList) {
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
            currSlice = stack.isEmpty() || !stack.peekFirst().getEndTime().equals(prevSlice.getEndTime()) ? null : stack.pollFirst();
        }

        ConcurrencySliceAsList concurrencySliceAsList = new ConcurrencySliceAsList(slicesWithMatchingEndTimes, new GenericCycleSlice(startTimeOfConcurrencySlice, endTimeOfConcurrencySlice, cycleDay));
        concurrencySliceList.add(concurrencySliceAsList);
    }

    private ConcurrencySliceAsList freezeDequeAsRisingConcurrencySlice(List<CycleSlice> stack, LocalTime startTime) {
        CycleSlice cycleSliceLast = stack.get(stack.size() - 1);
        return new ConcurrencySliceAsList(new ArrayList<>(stack), new GenericCycleSlice(cycleSliceLast.getStartTime(), startTime, cycleSliceLast.getCycleDay()));
    }

    /**
    * Outgoing slice needs to take account of deque slice removals and add new slices on the basis of the passing start boundaries.
     * CONSULT THE PNG DIAGRAM.
    * */
    private static @NotNull ConcurrencySliceAsList getOutgoingConcurrencySlice(CycleSlice slice, Deque<CycleSlice> stack) {
        if (stack.isEmpty()) throw new IllegalArgumentException("Cannot create slice from empty stack");
        CycleSlice peekLast = stack.peekLast();
        CycleSlice peekFirst = stack.peekFirst();
        return new ConcurrencySliceAsList(new ArrayList<>(stack), new GenericCycleSlice(peekLast.getStartTime(), slice.getStartTime(), peekFirst.getCycleDay()));
    }
}
