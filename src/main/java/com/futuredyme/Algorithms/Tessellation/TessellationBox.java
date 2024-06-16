package com.futuredyme.Algorithms.Tessellation;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;


public interface TessellationBox<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> extends Comparable<TessellationBox<T, W>>, ResourceMonitor {

    boolean assignWorkerGrouping(WorkerGrouping<T,W> workerGrouping, CanTessellate<T,W> employer);

    boolean contains(CanTessellate<T,W> iCanTessellate);

    boolean excludes(CanTessellate<T,W> iCanTessellate);

    boolean add(CanTessellate<T,W> iCanTessellate);

    boolean remove(CanTessellate<T,W> iCanTessellate);

    @NotNull Set<CanTessellate<T,W>> getContents(); // Returns an unmodifiable view of the items in the box.

    @NotNull Set<CanTessellate<T,W>> getContentsIncludingChildren();

    @NotNull Set<CanTessellate<T,W>> getContentsIncludingParents();

    @Nullable CanTessellate<T,W> getEmployerOf(Worker<T,W> tessellationUnit);

    @NotNull Set<WorkerGrouping<T,W>> getWorkerGroupings();

    void clearParents();

    Set<WorkerDomain<T,W>> getDomains();

    Set<WorkerDomain<T,W>> getDomains(WorkerGrouping<T,W> workerGrouping);

    Set<WorkerDomain<T,W>> getDomainsWithAvailability();

    Set<Worker<T,W>> getMappedWorkersIncludingParents();

    Set<Worker<T,W>> getMappedWorkersIncludingChildren();


    Set<Worker<T,W>> getUnMappedWorkersThisLevel();

    Set<Worker<T,W>> getUnAssignedWorkersFullHierarchy();

    int getDegreeOfNesting();

    int getId();
}

