package com.futuredyme.Data.HungarianAuction.TaskElements;

import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.List;
import java.util.Set;

public interface TaskSource<T> {

    TaskRequest<T> getLargestUnallocatedTask();
    TaskRequest<T> getTaskOfSize(int size);
    void receiveWorkerGrouping(WorkerGrouping<T> workerGrouping, EntryToken<T> entryToken);
    void recallWorkerGrouping(WorkerGrouping<T> workerGrouping, EntryToken<T> entryToken);

    List<EntryToken<T>> getUnfulfilledTokens();

    boolean hasTokensOfSize(int tokenSize);


    int getTotalTaskBandwidth();

    int getMaxTaskBandwidth();

    int getMaxUnallocatedTokenSize();

    int countTokensOfSize(int tokenSize);

    Set<WorkerDomain<T>> getUnusedDomains();


    void rebateToken(EntryToken<T> entryToken);

    List<T> getNodeLinks();
}
