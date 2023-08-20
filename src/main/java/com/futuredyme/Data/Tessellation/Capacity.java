package com.futuredyme.Data.Tessellation;

import com.futuredyme.Data.Scheduling.TimetablePeriod;

import java.util.Set;

public interface Capacity<U> {
    /**
     * Returns the size of the capacity.
     * @return The size of the capacity.
     */
    int getSize();

    /**
     * Returns the shape of the capacity.
     * @return A list representing the shape of the capacity.
     */
    Set<U> getShape();

    Capacity<U> getIntersectionOfCapacities(Capacity<U> otherCapacity);

    Capacity<U> getUnionOfCapacities(Capacity<U> otherCapacity);
}
