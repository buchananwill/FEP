package com.futuredyme.Data.HungarianAuction.Elements;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;

import java.util.List;
import java.util.Set;

public interface TaskSource<T> {

    void receiveWorkerGrouping(WorkerGrouping<T> workerGrouping, EntryToken<T> entryToken);

    List<EntryToken<T>> getUnfulfilledTokens();

    void resetTokens(int tokenSize);

    boolean hasTokensOfSize(int tokenSize);

    int getRemainingFeasibleWorkers(List<WorkerGrouping<T>> availableGroupings, int tokenSize);

    boolean workerGroupingIsFeasible(WorkerGrouping<CycleFactory> cycleFactoryWorkerGrouping);

    void recallWorkerGrouping(WorkerGrouping<T> workerGrouping, EntryToken<T> entryToken);

    boolean hasEnoughWorkersOfSize(int tokenSize);

    TaskRequest<T> getLargestUnallocatedTask();

    TaskRequest<T> getTaskOfSize(int size);
    int getTaskBandwidth();

    int getMaxUnallocatedTokenSize();

    int countTokensOfSize(int tokenSize);

    Set<WorkerDomain<T>> getUnusedDomains();


    void rebateToken(EntryToken<T> entryToken);
}
