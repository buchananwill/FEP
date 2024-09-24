package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;

import java.time.LocalTime;
import java.util.Objects;

public final class OutlierPair extends GenericCycleSlice implements CycleSlice {
    private final CycleSlice earliest;
    private final CycleSlice latest;

    public OutlierPair(CycleSlice earliest, CycleSlice latest) {
        super(earliest.getStartTime(), latest.getEndTime(), earliest.getCycleDay());
        if (earliest.getStartTime().isAfter(latest.getEndTime())) throw new IllegalArgumentException("Slices provided in wrong order.");
        this.earliest = earliest;
        this.latest = latest;
    }


    public CycleSlice earliest() {
        return earliest;
    }

    public CycleSlice latest() {
        return latest;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (OutlierPair) obj;
        return Objects.equals(this.earliest, that.earliest) &&
                Objects.equals(this.latest, that.latest);
    }

    @Override
    public int hashCode() {
        return Objects.hash(earliest, latest);
    }

    @Override
    public String toString() {
        return "OutlierPair[" +
                "earliest=" + earliest + ", " +
                "latest=" + latest + ']';
    }


}
