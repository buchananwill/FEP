package com.futuredyme.Algorithms.HungarianAuction.TaskElements;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface EntryTokenManager<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {
    void addAll(@NotNull List<EntryToken<T, W>> entryTokenList);

    /**
     * Once the TaskBatchQueue has been compiled, this will return an empty list.
     * */
    List<EntryToken<T, W>> peekUnusedTokenQueue();

    boolean hasNoPendingTokens();

    TaskRequest<T, W> getTaskOfSize(int size);

    void setTokenCompleted(EntryToken<T, W> entryToken);

    EntryToken<T, W> findLiveEntryToken();

    TaskRequest<T, W> getNextUnallocatedTask();

    void undoCompletedToken(@org.jetbrains.annotations.NotNull TaskRequest<T, W> taskRequest);

    TaskRequest<T, W> getTaskRequestFromToken(EntryToken<T, W> cycleFactoryEntryToken);

    int getTotalExpectedAllocation();

    int countPendingTokens();
}
