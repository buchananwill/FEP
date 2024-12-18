package com.futuredyme.Algorithms.HungarianAuction.TaskElements;

import com.futuredyme.Algorithms.HungarianAuction.Method.Assignment;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public interface TaskBatch<T extends TaskSource<T, W>, W extends WorkerGrouping<T, W>> {
    int getBatchSize();

    int getTotalTaskBandwidth();

    int getMaxTaskBandwidth();

    @NotNull
    Set<Assignment<T, W>> getOutcomes();

    void setOutcome(Set<Assignment<T, W>> outcomes);

    Set<TaskRequest<T, W>> getTasks();

    boolean isInBlacklistedState();

    void blackListCurrentState();

    int getDegreeOfNesting();

    int getTaskSize();

    int getId();
}
