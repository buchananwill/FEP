package com.futuredyme.Data.HungarianAuction;

import java.util.List;

public interface TaskSource<T> {

    public boolean joinAuction(int tokenSize, WorkerPool<T> inventory);

    void receiveWorker(Worker<T> worker);

    List<Integer> getRemainingTokens();

    void resetTokens(int tokenSize);

    boolean hasTokensOfSize(int tokenSize);

    int checkFeasibilityCount(WorkerPool<T> inventory, int tokenSize);

    List<Worker<T>> getEssentialWorkers();

    void recallWorker(Worker<T> tWorker);

    boolean hasEnoughWorkersOfSize(int tokenSize);

    TaskOffering<T> getTask();
}
