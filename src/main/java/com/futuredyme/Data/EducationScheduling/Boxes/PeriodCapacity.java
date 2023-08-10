package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Capacity;

import java.util.HashSet;
import java.util.Set;

public class PeriodCapacity implements Capacity<TimetablePeriod> {

    private final int size;

    private final Set<TimetablePeriod> shape;

    public PeriodCapacity(int capacitySizeLimit, Set<TimetablePeriod> capacityShape) {
        this.size = capacitySizeLimit;
        this.shape = capacityShape;
    }

    @Override
    public int getSize() {
        return size;
    }

    @Override
    public Set<TimetablePeriod> getShape() {
        return new HashSet<>(shape);
    }
}
