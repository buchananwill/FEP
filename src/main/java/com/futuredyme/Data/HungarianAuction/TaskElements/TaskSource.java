package com.futuredyme.Data.HungarianAuction.TaskElements;

import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.List;
import java.util.Set;

public interface TaskSource<T extends TaskSource<T,W>, W extends WorkerGrouping<T, W>> {

    TaskRequest<T, W> getLargestUnallocatedTask();
    TaskRequest<T, W> getTaskOfSize(int size);
    void receiveWorkerGrouping(WorkerGrouping<T, W> workerGrouping, EntryToken<T, W> entryToken);
    void recallWorkerGrouping(WorkerGrouping<T, W> workerGrouping, EntryToken<T, W> entryToken);

    List<EntryToken<T, W>> getUnfulfilledTokens();

    boolean hasTokensOfSize(int tokenSize);


    int getTotalTaskBandwidth();

    int getMaxTaskBandwidth();

    int getMaxUnallocatedTokenSize();

    int countTokensOfSize(int tokenSize);

    Set<WorkerDomain<T, W>> getUnusedDomains();


    void rebateToken(EntryToken<T, W> entryToken);

    List<T> getNodeLinks();
}
