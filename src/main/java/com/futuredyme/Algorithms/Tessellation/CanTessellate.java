package com.futuredyme.Algorithms.Tessellation;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.Set;

public interface CanTessellate<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {
    /**
     * Returns the shape of this item.
     *
     * @return A list representing the shape of this item.
     */
    Set<Worker<T,W>> getShape();

    /**
     * Returns the size of this item.
     * @return The size of this item.
     */
    int getSize();

    boolean getCompletedStatus();

    boolean overlaps(CanTessellate<T,W> otherTessellatable);
}
