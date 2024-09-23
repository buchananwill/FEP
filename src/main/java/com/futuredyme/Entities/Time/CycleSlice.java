package com.futuredyme.Entities.Time;

import java.time.LocalTime;
import java.util.Comparator;

public interface CycleSlice {
    LocalTime getStartTime();
    int getCycleDay();
    LocalTime getEndTime();
    default boolean overlaps(CycleSlice other) {
        if (other.equals(this)) return true;
        if (other.getCycleDay() != this.getCycleDay()) return false;
        return other.getStartTime().isBefore(this.getEndTime()) && other.getEndTime().isAfter(this.getStartTime());
    };



}
