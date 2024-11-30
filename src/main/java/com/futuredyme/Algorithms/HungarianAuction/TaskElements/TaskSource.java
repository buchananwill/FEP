package com.futuredyme.Algorithms.HungarianAuction.TaskElements;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.QueueTree.QueueProcessInterceptor;
import com.futuredyme.Algorithms.QueueTree.QueueProcessObserver;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

public interface TaskSource<T extends TaskSource<T,W>, W extends WorkerGrouping<T, W>> extends QueueProcessObserver {

    void setQueueProcessInterceptor(QueueProcessInterceptor queueProcessInterceptor);

    /**
     * Must return the largest task from the queue.
     * */
    TaskRequest<T, W> getTaskRequest();

    /**
     * Returns a task of the given size.
     * */
    TaskRequest<T, W> getTaskRequest(Integer size);

    double offerFee(W workerGrouping, TaskRequest<T,W> taskRequest);

    void receiveWorkerGrouping(@NotNull WorkerGrouping<T, W> workerGrouping, @NotNull TaskRequest<T, W> taskRequest);
    void recallWorkerGrouping(@NotNull WorkerGrouping<T, W> workerGrouping, @NotNull TaskRequest<T, W> taskRequest);

    TaskSource<T, W> unboxSource();

    boolean hasTokensOfSize(int tokenSize);


    int getTotalTaskBandwidth(TaskRequest<T,W> taskRequest);

    int getMaxTaskBandwidth(TaskRequest<T,W> taskRequest);

    int getMaxUnallocatedTokenSize();



    Set<WorkerDomain<T, W>> getUnusedDomains();


    List<T> getNodeLinks();

    List<EntryToken<T, W>> getUnusedTokenList();
}
