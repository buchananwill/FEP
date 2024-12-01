package com.futuredyme.Algorithms.HungarianAuction.TaskElements;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import jakarta.validation.constraints.NotNull;

import java.util.*;

public class GenericEntryTokenManager<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> implements EntryTokenManager<T,W> {

    protected final PriorityQueue<EntryToken<T, W>> entryTokenPriorityQueue = new PriorityQueue<>((token1, token2) -> token2.size() - token1.size());
    protected final Map<EntryToken<T, W>, TaskRequest<T, W>> tokenTaskRequestLinkedHashMap = new LinkedHashMap<>();
    protected final LinkedHashSet<EntryToken<T, W>> completedAllocationTokens = new LinkedHashSet<>();

    protected TaskSource<T, W> getTaskSource() {
        return taskSource;
    }

    private final TaskSource<T, W> taskSource;

    public GenericEntryTokenManager(TaskSource<T,W> taskSource) {
        this.taskSource = taskSource;
    }

    @Override
    public void addAll(@NotNull List<EntryToken<T, W>> entryTokenList) {
        entryTokenPriorityQueue.addAll(entryTokenList);
    }

    @Override
    public List<EntryToken<T, W>> peekUnusedTokenQueue() {
        return List.copyOf(entryTokenPriorityQueue);
    }

    @Override
    public boolean hasNoPendingTokens() {
        return tokenTaskRequestLinkedHashMap.isEmpty();
    }

    @Override
    public TaskRequest<T, W> getTaskOfSize(int size) {
        EntryToken<T, W> factoryEntryToken = entryTokenPriorityQueue.stream().filter(token -> token.size() == size).findFirst().orElseThrow();
        entryTokenPriorityQueue.remove(factoryEntryToken);
        tokenTaskRequestLinkedHashMap.put(factoryEntryToken, new TaskRequest<>(this.taskSource, factoryEntryToken));
        return tokenTaskRequestLinkedHashMap.get(factoryEntryToken);
    }

    @Override
    public void setTokenCompleted(EntryToken<T, W> entryToken) {
        tokenTaskRequestLinkedHashMap.remove(entryToken);
        completedAllocationTokens.add(entryToken);
    }

    @Override
    public EntryToken<T,W> findLiveEntryToken() {
        List<EntryToken<T, W>> list = tokenTaskRequestLinkedHashMap.keySet().stream().filter(EntryToken::isAuctionIsLive).toList();
        if (list.size() != 1)
            throw new IllegalStateException("Exactly one entry token must be active to call this method: " + list.size());
        else return list.get(0);
    }

    /**
     * This implementation returns the largest entry token.
     * */
    @Override
    public TaskRequest<T, W> getNextUnallocatedTask() {
        if (entryTokenPriorityQueue.isEmpty()) throw new IllegalArgumentException("No tokens remaining in queue: cannot create new Task");
        EntryToken<T, W> entryToken = entryTokenPriorityQueue.poll();
        tokenTaskRequestLinkedHashMap.put(entryToken, new TaskRequest<>(this.taskSource, entryToken));
        return tokenTaskRequestLinkedHashMap.get(entryToken);
    }

    @Override
    public void undoCompletedToken(@org.jetbrains.annotations.NotNull TaskRequest<T, W> taskRequest) {
        completedAllocationTokens.remove(taskRequest.getEntryToken());
        tokenTaskRequestLinkedHashMap.put(taskRequest.getEntryToken(), taskRequest);
    }

    @Override
    public TaskRequest<T, W> getTaskRequestFromToken(EntryToken<T, W> cycleFactoryEntryToken) {
        return tokenTaskRequestLinkedHashMap.get(cycleFactoryEntryToken);
    }

    @Override
    public int getTotalExpectedAllocation() {
        Set<EntryToken<T,W>> tokenSet = new HashSet<>();
        tokenSet.addAll(entryTokenPriorityQueue);
        tokenSet.addAll(tokenTaskRequestLinkedHashMap.keySet());
        tokenSet.addAll(completedAllocationTokens);
        return tokenSet.stream()
                .mapToInt(EntryToken::size)
                .reduce(Integer::sum)
                .orElse(0);
    }

    @Override
    public int countPendingTokens() {
        return tokenTaskRequestLinkedHashMap.size();
    }
}
