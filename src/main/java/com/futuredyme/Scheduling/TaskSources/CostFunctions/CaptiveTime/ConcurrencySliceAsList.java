package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;

import java.time.LocalTime;
import java.util.List;

public class ConcurrencySliceAsList implements CycleSlice, ConcurrencySlice {

    @Override
    public List<CycleSlice> getCycleSlices() {
        return cycleSlices;
    }

    @Override
    public int getConcurrencyCount() {
        return cycleSlices.size();
    }

    private final List<CycleSlice> cycleSlices;
    private final CycleSlice cycleSlice;


    @Override
    public LocalTime getStartTime() {
        return cycleSlice.getStartTime();
    }

    @Override
    public int getCycleDay() {
        return cycleSlice.getCycleDay();
    }

    @Override
    public LocalTime getEndTime() {
        return cycleSlice.getEndTime();
    }

    @Override
    public boolean overlaps(CycleSlice other) {
        return cycleSlice.overlaps(other);
    }

    /**
     * Validating Constructor takes O(n) time.
     * */
    public ConcurrencySliceAsList(List<CycleSlice> overlappingSlices, CycleSlice overlapBoundaries) {
        this.cycleSlice = overlapBoundaries;
        boolean allMatch = overlappingSlices.stream()
                .allMatch(overlapBoundaries::overlaps);
        if (!allMatch)
            throw new IllegalArgumentException("Non overlapping cycle slice added. OverlapSlice must represent a CycleSlice where the given set are ALL concurrent");
        this.cycleSlices = overlappingSlices;
    }



}
