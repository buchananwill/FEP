package com.futuredyme.Data.Tessellation;

import java.util.Set;

public interface CanTessellate<U> {
    /**
     * Returns the shape of this item.
     * @return A list representing the shape of this item.
     */
    Set<U> getShape();

    /**
     * Returns the size of this item.
     * @return The size of this item.
     */
    int getSize();

    boolean isIncomplete();
}
