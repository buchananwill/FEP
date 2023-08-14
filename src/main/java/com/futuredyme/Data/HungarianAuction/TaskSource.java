package com.futuredyme.Data.HungarianAuction;

import java.util.List;

public interface TaskSource<T> {

    public boolean joinAuction(int tokenSize, WorkerPool<T> inventory);

    void receiveWorkerGrouping(WorkerGrouping<T> workerGrouping);

    List<Integer> getRemainingTokens();

    void resetTokens(int tokenSize);

    boolean hasTokensOfSize(int tokenSize);

    int getFeasibilitySurplus(List<WorkerGrouping<T>> availableGroupings, int tokenSize);

    List<Worker<T>> getEssentialWorkers(int tokenSize);

    void recallWorkerGrouping(WorkerGrouping<T> workerGrouping);

    boolean hasEnoughWorkersOfSize(int tokenSize);

    TaskOffering<T> getTask();
}
