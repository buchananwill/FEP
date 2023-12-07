package com.futuredyme.Data.Tessellation;

import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

public interface TessellationSolver<T> {
    @NotNull
    Set<TessellationBox<T>> getTessellatedItems();

    boolean solve(List<CanTessellate<T>> itemsToBeTessellated, int maxSizePerBox);
}