package com.futuredyme.Data.Tessellation;

import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

public interface TessellationSolver<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {
    @NotNull
    Set<TessellationBox<T, W>> getTessellatedItems();

    boolean solve(List<CanTessellate<T, W>> itemsToBeTessellated, int maxSizePerBox);
}