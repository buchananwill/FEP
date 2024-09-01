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

    static Comparator<CycleSlice> comparator() {
        return (slice1, slice2) -> {
            if (slice1.equals(slice2)) return 0;
            if (slice1.getCycleDay() != slice2.getCycleDay()) return slice1.getCycleDay() - slice2.getCycleDay();
            int startTimeComparison = slice1.getStartTime().compareTo(slice2.getStartTime());
            if (startTimeComparison != 0) return startTimeComparison;
            else return slice1.getEndTime().compareTo(slice2.getEndTime());
        };
    }

}
