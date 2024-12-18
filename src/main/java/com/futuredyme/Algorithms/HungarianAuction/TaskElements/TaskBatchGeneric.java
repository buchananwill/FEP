package com.futuredyme.Algorithms.HungarianAuction.TaskElements;

import com.futuredyme.Algorithms.HungarianAuction.Method.Assignment;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class TaskBatchGeneric<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> implements TaskBatch<T, W> {



    private static final int NO_NESTING = 0;
    private static final int BASE_TASK_SIZE = 1;
    private static final AtomicInteger taskBatchCounter = new AtomicInteger();
    private static final Logger log = LoggerFactory.getLogger(TaskBatchGeneric.class);
    private final Set<TaskRequest<T, W>> tasks = new HashSet<>();
    @Getter
    private final int degreeOfNesting;
    @Getter
    private final int taskSize;
    @Getter
    private final int id;
    private final List<AuctionHouseStateChunked> blacklistedAuctionStates = new ArrayList<>();
    private final Supplier<AuctionHouseStateChunked> stateChunkedSupplier;
    private Set<Assignment<T,W>> outcomes;

    public TaskBatchGeneric(Collection<TaskRequest<T, W>> taskRequests, int degreeOfNesting, int taskSize, Supplier<AuctionHouseStateChunked> stateChunkedSupplier) {
        this.stateChunkedSupplier = stateChunkedSupplier;
        id = taskBatchCounter.getAndIncrement();
        this.degreeOfNesting = degreeOfNesting;
        this.taskSize = taskSize;
        if (taskRequests.isEmpty()) throw new IllegalArgumentException(
                "No tasks provided: " +
                        this +
                        " : " +
                        taskRequests);
        validateTaskRequests(taskRequests);
    }

    private void validateTaskRequests(Collection<TaskRequest<T,W>> taskRequests) {
        for (TaskRequest<T,W> tTaskRequest : taskRequests) {
            if (tTaskRequest.getEntryTokenSize() != this.taskSize)
                throw new IllegalArgumentException("Tasks must all have matching size: " + tTaskRequest + " not of size " + this.taskSize);
            else tasks.add(tTaskRequest);
        }
    }

    public static <T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> Comparator<TaskBatch<T,W>> getComparator() {
        Comparator<TaskBatch<T,W>> taskSize = Comparator.comparing(TaskBatch::getTaskSize);
        Comparator<TaskBatch<T,W>> size = Comparator.comparing(TaskBatch::getBatchSize);
        Comparator<TaskBatch<T,W>> totalBandwidth = Comparator.comparing(TaskBatch::getTotalTaskBandwidth);
        Comparator<TaskBatch<T,W>> maxBandwidth = Comparator.comparing(TaskBatch::getMaxTaskBandwidth);
        Comparator<TaskBatch<T,W>> taskID = Comparator.comparing(TaskBatch::getId);
        return taskSize.reversed()
                .thenComparing(size)
                .thenComparing(totalBandwidth.reversed())
                .thenComparing(maxBandwidth.reversed())
                .thenComparing(taskID);
    }




    @Override
    public int getBatchSize() {
        return tasks.size();
    }

    /**
     * Returns the combined bandwidth of all the tasks in this batch.
     * */
    @Override
    public int getTotalTaskBandwidth() {
        return tasks.stream()
                .map(tr -> tr.getTaskSource().getTotalTaskBandwidth(tr))
                .mapToInt(Integer::intValue)
                .sum();
    }

    /**
     * Returns the max bandwidth value for any individual source in this batch.
     * */
    @Override
    public int getMaxTaskBandwidth() {
        return tasks.stream()
                .map(tr -> tr.getTaskSource().getMaxTaskBandwidth(tr))
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, degreeOfNesting, taskSize);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskBatchGeneric<?, ?> taskBatch = (TaskBatchGeneric<?, ?>) o;

        return id == taskBatch.id;
    }

    @Override
    public String toString() {
        return "TaskBatch{" +
                "; Nesting: " + degreeOfNesting +
                "; TaskLength: " + getTaskSize() +
                "; Size: " + getBatchSize() +
                "; tasks=" + tasks +
                '}';
    }

    @Override
    @NotNull
    public Set<Assignment<T, W>> getOutcomes() {
        if (outcomes == null) return new HashSet<>();
        return outcomes;
    }

    @Override
    public void setOutcome(Set<Assignment<T, W>> outcomes) {
        this.outcomes = outcomes;
    }

    @Override
    public Set<TaskRequest<T, W>> getTasks() {
        return new HashSet<>(tasks);
    }

    @Override
    public boolean isInBlacklistedState() {
        if (stateChunkedSupplier == null) {
            throw new IllegalStateException("Cannot check blacklisting without stateChunked supplier");
        }
        AuctionHouseStateChunked auctionHouseStateChunked = stateChunkedSupplier.get();
        return blacklistedAuctionStates.stream().anyMatch(auctionHouseStateChunked::equals);
    }

    @Override
    public void blackListCurrentState() {
        if (stateChunkedSupplier == null) {
            throw new IllegalStateException("Cannot add blacklisting without stateChunked supplier");
        }
        AuctionHouseStateChunked auctionHouseStateChunked = stateChunkedSupplier.get();
        // TODO remove this once we're sure double blacklisting can't occur.
        boolean alreadyBlacklisted = blacklistedAuctionStates.stream().anyMatch(auctionHouseStateChunked::equals);
        if (alreadyBlacklisted) {
            log.error("Double blacklisting error");
        } else {
            blacklistedAuctionStates.add(auctionHouseStateChunked);
        }
    }
}
