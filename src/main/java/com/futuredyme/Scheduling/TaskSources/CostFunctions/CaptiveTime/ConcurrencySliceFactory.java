package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class ConcurrencySliceFactory {

    public List<ConcurrencySlice> create(List<CycleSlice> cycleSlices) {
        ArrayList<CycleSlice> cycleSliceSortedList = new ArrayList<>(cycleSlices);
        cycleSliceSortedList.sort(CycleSlice.comparator());
        List<ConcurrencySlice> concurrencySliceList = new ArrayList<>();
        Deque<CycleSlice> stack = new ArrayDeque<>();
        CycleSlice prevSlice = null;
        LocalTime sliceStartTime = null;
        LocalTime sliceEndTime = null;
        /*
         * 1. Equality scenario: keep adding slices
         * 2. Overlap boundary:
         *       i. overlaps everything: add the previous set of slices to a concurrency slice and push in the new slice.
         *       ii. overlaps some: remove the un-overlapped slices and push in the new slice.
         * 3. No overlap: start new stack
         * */
        for (CycleSlice nextSlice : cycleSliceSortedList) {
            CycleSlice firstSliceInDeque = stack.peekFirst();
            CycleSlice lastSliceInDeque = stack.peekLast();
            if (firstSliceInDeque == null || firstSliceInDeque.equals(nextSlice)) {
                stack.push(nextSlice);
            } else if (nextSlice.overlaps(firstSliceInDeque)) {
                /*
                * 1. Archive current deque state
                */

                ConcurrencySliceAsList outgoingConcurrencySlice = getOutgoingConcurrencySlice(nextSlice, stack);
                concurrencySliceList.add(outgoingConcurrencySlice);

                /*
                * 2. Add new slice
                * */
                stack.addLast(nextSlice);

            } else {
                ConcurrencySliceAsList outgoingConcurrencySlice = getOutgoingConcurrencySlice(nextSlice, stack);
                concurrencySliceList.add(outgoingConcurrencySlice);
                while (!stack.isEmpty() && !nextSlice.overlaps(stack.peekFirst())) {
                    stack.pollFirst();
                }
            }

        }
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
