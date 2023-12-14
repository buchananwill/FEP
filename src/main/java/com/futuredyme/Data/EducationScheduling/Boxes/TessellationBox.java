package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Data.Tessellation.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Needs to build on the domain, subdomain hierarchy.
 * Domain needs to replace capacity.
 */
public interface TessellationBox<T> extends Comparable<TessellationBox<T>> {

    boolean assignWorkerGrouping(WorkerGrouping<T> workerGrouping, CanTessellate<T> employer);

    int countBoxIntersections();

    boolean contains(CanTessellate<T> iCanTessellate);

    boolean excludes(CanTessellate<T> iCanTessellate);

    boolean add(CanTessellate<T> iCanTessellate);

    boolean remove(CanTessellate<T> iCanTessellate);

    @NotNull Set<CanTessellate<T>> getContents(); // Returns an unmodifiable view of the items in the box.

    @NotNull Set<CanTessellate<T>> getContentsIncludingChildren();

    @NotNull Set<CanTessellate<T>> getContentsIncludingParents();

    @Nullable CanTessellate<T> getEmployerOf(Worker<T> tessellationUnit);

    @NotNull Set<WorkerGrouping<T>> getWorkerGroupings();
    @NotNull Set<WorkerGrouping<T>> getWorkerGroupings(int workerGroupingSize);

    void clearParent();

    Set<WorkerDomain<T>> getDomains();

    Set<WorkerDomain<T>> getDomains(WorkerGrouping<T> workerGrouping);

    Set<WorkerDomain<T>> getDomainsWithAvailability();

    Set<Worker<T>> getMappedWorkersIncludingParents();

    Set<Worker<T>> getMappedWorkersIncludingChildren();


    Set<Worker<T>> getUnMappedWorkersThisLevel();

    Set<Worker<T>> getUnMappedWorkersIncludingParents();

    Set<Worker<T>> getUnMappedWorkersFullHierarchy();

    int getDegreeOfNesting();
}

