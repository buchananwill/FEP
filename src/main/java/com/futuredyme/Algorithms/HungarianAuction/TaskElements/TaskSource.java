package com.futuredyme.Algorithms.HungarianAuction.TaskElements;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

public interface TaskSource<T extends TaskSource<T,W>, W extends WorkerGrouping<T, W>> {

    TaskRequest<T, W> getLargestUnallocatedTask();
    TaskRequest<T, W> getTaskOfSize(int size);

    double offerFee(W workerGrouping, TaskRequest<T,W> taskRequest);

    void receiveWorkerGrouping(@NotNull WorkerGrouping<T, W> workerGrouping, @NotNull TaskRequest<T, W> taskRequest);
    void recallWorkerGrouping(@NotNull WorkerGrouping<T, W> workerGrouping, @NotNull TaskRequest<T, W> taskRequest);

    TaskSource<T, W> unboxSource();

    boolean hasTokensOfSize(int tokenSize);


    int getTotalTaskBandwidth();

    int getMaxTaskBandwidth();

    int getMaxUnallocatedTokenSize();



    Set<WorkerDomain<T, W>> getUnusedDomains();


    List<T> getNodeLinks();

    List<EntryToken<T, W>> getUnusedTokenList();
}
