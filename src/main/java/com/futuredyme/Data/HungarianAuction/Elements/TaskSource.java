package com.futuredyme.Data.HungarianAuction.Elements;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;

import java.util.List;
import java.util.Set;

public interface TaskSource<T> {

    TaskRequest<T> getLargestUnallocatedTask();
    TaskRequest<T> getTaskOfSize(int size);
    void receiveWorkerGrouping(WorkerGrouping<T> workerGrouping, EntryToken<T> entryToken);
    void recallWorkerGrouping(WorkerGrouping<T> workerGrouping, EntryToken<T> entryToken);

    List<EntryToken<T>> getUnfulfilledTokens();

    boolean hasTokensOfSize(int tokenSize);

    boolean workerGroupingIsFeasible(WorkerGrouping<CycleFactory> cycleFactoryWorkerGrouping);



    int getTaskBandwidth();

    int getMaxUnallocatedTokenSize();

    int countTokensOfSize(int tokenSize);

    Set<WorkerDomain<T>> getUnusedDomains();


    void rebateToken(EntryToken<T> entryToken);
}
