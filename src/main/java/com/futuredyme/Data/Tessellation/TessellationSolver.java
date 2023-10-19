package com.futuredyme.Data.Tessellation;

import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;

import java.util.List;
import java.util.Set;

public interface TessellationSolver<T> {
    Set<TessellationBox<T>> getTessellatedItems();

    boolean solve(List<CanTessellate<T>> itemsToBeTessellated, int maxSizePerBox);
}