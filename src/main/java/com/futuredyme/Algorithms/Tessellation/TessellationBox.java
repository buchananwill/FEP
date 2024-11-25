package com.futuredyme.Algorithms.Tessellation;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.Set;


public interface TessellationBox<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> extends Comparable<TessellationBox<T, W>>, ResourceMonitor {

    boolean assignWorkerGrouping(WorkerGrouping<T,W> workerGrouping, CanTessellate<T,W> employer);

    boolean excludes(CanTessellate<T,W> iCanTessellate);

    boolean add(CanTessellate<T,W> iCanTessellate);

    boolean remove(CanTessellate<T,W> iCanTessellate);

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

