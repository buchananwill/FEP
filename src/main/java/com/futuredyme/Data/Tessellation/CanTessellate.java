package com.futuredyme.Data.Tessellation;

import com.futuredyme.Data.HungarianAuction.WorkerElements.Worker;

import java.util.Set;

public interface CanTessellate<T> {
    /**
     * Returns the shape of this item.
     *
     * @return A list representing the shape of this item.
     */
    Set<Worker<T>> getShape();

    /**
     * Returns the size of this item.
     * @return The size of this item.
     */
    int getSize();

    boolean getCompletedStatus();

    boolean overlaps(CanTessellate<T> otherTessellatable);
}
