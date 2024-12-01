package com.futuredyme.Algorithms.Tessellation;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.BitSet;
import java.util.Set;


public interface TessellationBox<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> extends Comparable<TessellationBox<T, W>>, ResourceMonitor {

    boolean assignWorkerGrouping(WorkerGrouping<T,W> workerGrouping);

    boolean excludes(Set<Worker<T,W>> iCanTessellate);

    boolean add(Set<Worker<T,W>> iCanTessellate);

    boolean unassignSet(Set<Worker<T,W>> iCanTessellate);

    void clearParents();

    Set<WorkerDomain<T,W>> getDomains();

    Set<WorkerDomain<T,W>> getDomains(WorkerGrouping<T,W> workerGrouping);

    Set<WorkerDomain<T,W>> getDomainsWithAvailability();

    /**
     * Bits are set TRUE for unassigned, i.e. available workers.
     * */
    BitSet getAvailableWorkersFullHierarchy();

    int getDegreeOfNesting();

    int getId();
}

