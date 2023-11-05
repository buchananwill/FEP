package com.futuredyme.Data.HungarianAuction.Elements;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TaskBatch<T> {

    private static final int NO_NESTING = 0;
    private static final int BASE_TASK_SIZE = 1;
    private final Set<TaskRequest<T>> tasks = new HashSet<>();

    private final int degreeOfNesting;

    private static final AtomicInteger taskBatchCounter = new AtomicInteger();

    private final int taskSize;

    private final int taskBatchID;

    public TaskBatch(Collection<TaskRequest<T>> taskRequests) {
        this(taskRequests, NO_NESTING, BASE_TASK_SIZE);
    }

    public TaskBatch(Collection<TaskRequest<T>> taskRequests, int degreeOfNesting, int taskSize) {
        taskBatchID = taskBatchCounter.getAndIncrement();
        this.degreeOfNesting = degreeOfNesting;
        this.taskSize = taskSize;
        if (taskRequests.isEmpty()) throw new IllegalArgumentException(
                "No tasks provided: " +
                        this +
                        " : " +
                        taskRequests);
        validateTaskRequests(taskRequests);
    }

    public static <T> Comparator<TaskBatch<T>> getComparator() {
        Comparator<TaskBatch<T>> nesting = Comparator.comparing(TaskBatch::getDegreeOfNesting);
        Comparator<TaskBatch<T>> taskLength = Comparator.comparing(TaskBatch::getTaskLength);
        Comparator<TaskBatch<T>> size = Comparator.comparing(TaskBatch::size);
        Comparator<TaskBatch<T>> bandwidth = Comparator.comparing(TaskBatch::getTotalTaskBandwidth);
        Comparator<TaskBatch<T>> taskID = Comparator.comparing(TaskBatch::hashCode);

        return nesting // Least nesting first - i.e. the root of the allocation tree.
                .thenComparing(taskLength.reversed())  // Largest task lengths first.
                .thenComparing(size) // Batches with fewest tasks first, to keep the combinations suppressed.
                .thenComparing(bandwidth.reversed()) // Bigger bandwidth first.
                .thenComparing(taskID); // Tie-breaker using the ID.

    }

    private void validateTaskRequests(Collection<TaskRequest<T>> taskRequests) {
        for (TaskRequest<T> tTaskRequest : taskRequests) {
            if (tTaskRequest.getEntryTokenSize() != this.taskSize)
                throw new IllegalArgumentException("Tasks must all have matching size: " + tTaskRequest + " not of size " + this.taskSize);
            else tasks.add(tTaskRequest);
        }
    }

    // TODO Make taskSize an explicit property, and check that all offerings match?
    public int getTaskLength(){
        return this.taskSize;
    }

    public int getTotalTaskBandwidth() {
        return tasks.stream()
                .map(TaskRequest::getTaskSource)
                .mapToInt(TaskSource::getTotalTaskBandwidth)
                .sum();
    }

    public int getMaxTaskBandwidth() {
        return tasks.stream()
                .map(TaskRequest::getTaskSource)
                .mapToInt(TaskSource::getMaxTaskBandwidth)
                .max()
                .orElse(0);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskBatch<?> taskBatch = (TaskBatch<?>) o;

        return taskBatchID == taskBatch.taskBatchID;
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskBatchID, degreeOfNesting, taskSize);
    }

    @Override
    public String toString() {
        return "TaskBatch{" +
                "; Nesting: " + degreeOfNesting +
                "; TaskLength: " + getTaskLength() +
                "; Size: " + size() +
                "; tasks=" + tasks +
                '}';
    }

    public Set<TaskRequest<T>> getTasks() {
        return new HashSet<>(tasks);
    }

    public int size() {
        return tasks.size();
    }

    public int getDegreeOfNesting() {
        return this.degreeOfNesting;
    }
}
