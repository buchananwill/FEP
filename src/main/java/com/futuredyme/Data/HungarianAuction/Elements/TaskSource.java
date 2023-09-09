package com.futuredyme.Data.HungarianAuction.Elements;

import com.futuredyme.Data.Tessellation.Domain;

import java.util.List;
import java.util.Set;

public interface TaskSource<T> {

    void receiveWorkerGrouping(WorkerGrouping<T> workerGrouping, EntryToken<T> entryToken);

    List<EntryToken<T>> getUnfulfilledTokens();

    void resetTokens(int tokenSize);

    boolean hasTokensOfSize(int tokenSize);

    int getRemainingFeasibleWorkers(List<WorkerGrouping<T>> availableGroupings, int tokenSize);

    void recallWorkerGrouping(WorkerGrouping<T> workerGrouping);

    boolean hasEnoughWorkersOfSize(int tokenSize);

    TaskOffering<T> getTask();

    int getTaskBandwidth();

    int getMaxUnallocatedTokenSize();

    int countTokensOfSize(int tokenSize);

    Set<Domain<Worker<T>>> getUnusedDomains();
}
