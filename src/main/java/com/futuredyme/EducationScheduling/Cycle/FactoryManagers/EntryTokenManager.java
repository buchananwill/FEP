package com.futuredyme.EducationScheduling.Cycle.FactoryManagers;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import jakarta.validation.constraints.NotNull;

import java.util.*;

public class EntryTokenManager<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {

    private final T taskSource;

    protected final PriorityQueue<EntryToken<T, W>> entryTokenPriorityQueue = new PriorityQueue<>((token1, token2) -> token2.size() - token1.size());
    protected final Map<EntryToken<T, W>, TaskRequest<T, W>> tokenTaskRequestLinkedHashMap = new LinkedHashMap<>();
    protected final List<EntryToken<T, W>> completedAllocationTokens = new LinkedList<>();

    public EntryTokenManager(T taskSource) {
        this.taskSource = taskSource;
    }

    public void addAll(@NotNull List<EntryToken<T, W>> entryTokenList) {
        entryTokenPriorityQueue.addAll(entryTokenList);
    }

    public boolean hasNoUnusedTokens() {
        return entryTokenPriorityQueue.isEmpty();
    }

    public List<EntryToken<T, W>> getUnusedTokens() {
        return entryTokenPriorityQueue.stream().toList();
    }

    public int getUnusedTokensValue() {
        return entryTokenPriorityQueue.stream().mapToInt(EntryToken::size).sum();
    }

    public boolean hasNoPendingTokens() {
        return tokenTaskRequestLinkedHashMap.isEmpty();
    }

    public EntryToken<T, W> getNextToken() {
        EntryToken<T, W> entryToken = entryTokenPriorityQueue.poll();
        tokenTaskRequestLinkedHashMap.put(entryToken, new TaskRequest<>(this.taskSource, entryToken));
        return entryToken;
    }

    public TaskRequest<T, W> getTaskOfSize(int size) {
        EntryToken<T, W> factoryEntryToken = entryTokenPriorityQueue.stream().filter(token -> token.size() == size).findFirst().orElseThrow();
        entryTokenPriorityQueue.remove(factoryEntryToken);
        tokenTaskRequestLinkedHashMap.put(factoryEntryToken, new TaskRequest<>(this.taskSource, factoryEntryToken));
        return tokenTaskRequestLinkedHashMap.get(factoryEntryToken);
    }

    public void setTokenCompleted(EntryToken<T, W> entryToken) {
        tokenTaskRequestLinkedHashMap.remove(entryToken);
        completedAllocationTokens.add(entryToken);
    }

    public boolean hasTokensOfSize(int tokenSize) {
        return entryTokenPriorityQueue.stream().anyMatch(token -> token.size() == tokenSize);
    }

    public int getMaxUnallocatedTokenSize() {
        return entryTokenPriorityQueue.stream().map(EntryToken::size).max(Comparator.naturalOrder()).orElse(0);
    }

    public int countTokensOfSize(int tokenSize) {
        return (int) entryTokenPriorityQueue.stream().filter(cycleFactoryEntryToken -> cycleFactoryEntryToken.size() == tokenSize).count();
    }

    public EntryToken<T,W> findLiveEntryToken() {
        List<EntryToken<T, W>> list = tokenTaskRequestLinkedHashMap.keySet().stream().filter(EntryToken::isAuctionIsLive).toList();
        if (list.size() != 1)
            throw new IllegalStateException("Exactly one entry token must be active to call this method: " + list.size());
        else return list.get(0);
    }

    public TaskRequest<T, W> getLargestUnallocatedTask() {
        EntryToken<T, W> nextAllocationToken = getNextToken();
        return tokenTaskRequestLinkedHashMap.get(nextAllocationToken);
    }

    public void undoCompletedToken(@org.jetbrains.annotations.NotNull TaskRequest<T, W> taskRequest) {
        completedAllocationTokens.remove(taskRequest.getEntryToken());
        tokenTaskRequestLinkedHashMap.put(taskRequest.getEntryToken(), taskRequest);
    }

    public TaskRequest<T, W> getTaskRequestFromToken(EntryToken<T, W> cycleFactoryEntryToken) {
        return tokenTaskRequestLinkedHashMap.get(cycleFactoryEntryToken);
    }
}
