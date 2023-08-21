package com.futuredyme.Data.Tessellation.Boxes;

import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Capacity;

import java.util.List;
import java.util.Set;

public interface TessellationBox<U> extends Comparable<TessellationBox<U>>{

    int countBoxIntersections();
    Capacity<U> getTotalCapacity();
    Capacity<U> getOccupied();
    Capacity<U> getResidual();
    boolean contains(CanTessellate<U> iCanTessellate);
    boolean excludes(CanTessellate<U> iCanTessellate);
    boolean couldInclude(CanTessellate<U> iCanTessellate);
    boolean add(CanTessellate<U> iCanTessellate);
    boolean remove(CanTessellate<U> iCanTessellate);
    Set<CanTessellate<U>> getContents(); // Returns an unmodifiable view of the items in the box.

    List<CanTessellate<U>> getOwnersOf(U tessellationUnit);
}

