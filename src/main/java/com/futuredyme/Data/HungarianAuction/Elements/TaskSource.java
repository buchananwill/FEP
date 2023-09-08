package com.futuredyme.Data.HungarianAuction.Elements;

import java.util.List;

public interface TaskSource<T> {

    void receiveWorkerGrouping(WorkerGrouping<T> workerGrouping, EntryToken<T> entryToken);

    List<EntryToken<T>> getRemainingTokens();

    void resetTokens(int tokenSize);

    boolean hasTokensOfSize(int tokenSize);

    int getRemainingFeasibleWorkers(List<WorkerGrouping<T>> availableGroupings, int tokenSize);

    void recallWorkerGrouping(WorkerGrouping<T> workerGrouping);

    boolean hasEnoughWorkersOfSize(int tokenSize);

    TaskOffering<T> getTask();

    int getTaskBandwidth();

    int getMaxUnallocatedTokenSize();

    int countTokensOfSize(int tokenSize);
}
