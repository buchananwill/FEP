package com.futuredyme.Data.Tessellation.Graphs;

import com.futuredyme.Data.Tessellation.CanTessellate;

import java.util.Set;

public interface TessellationGraph<U> extends Comparable<TessellationGraph<U>> {

    int nodeCount();
    int sizeInU();
    Set<CanTessellate<U>> getAllNodes();

    boolean canJoin(CanTessellate<U> node);

    boolean contains(CanTessellate<U> node);

    TessellationGraph<U> join(CanTessellate<U> node);

    TessellationGraph<U> leave(CanTessellate<U> node);

}
