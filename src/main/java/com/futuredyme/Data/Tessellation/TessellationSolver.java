package com.futuredyme.Data.Tessellation;

import java.util.Set;

public interface TessellationSolver<T, U> {
    boolean solve(Set<CanTessellate<U>> itemsToBeTessellated);
}