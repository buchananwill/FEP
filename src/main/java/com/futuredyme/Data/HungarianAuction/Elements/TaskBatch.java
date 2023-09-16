package com.futuredyme.Data.HungarianAuction.Elements;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TaskBatch<T> implements Comparable<TaskBatch<T>>{

    private final Set<TaskOffering<T>> tasks = new HashSet<>();

    private static final AtomicInteger taskBatchCounter = new AtomicInteger();

    private final int taskBatchID;

    public TaskBatch(Collection<TaskOffering<T>> taskOfferings) {
        if (taskOfferings.isEmpty()) throw new IllegalArgumentException(
                "No tasks provided: " +
                        this +
                        " : " +
                        taskOfferings);
        tasks.addAll(taskOfferings);
        taskBatchID = taskBatchCounter.getAndIncrement();
    }

    // TODO Make taskSize an explicit property, and check that all offerings match?
    public int getMaxTaskSize(){
        OptionalInt max = tasks.stream()
                .mapToInt(TaskOffering::getEntryTokenSize)
                .max();

        return max.isPresent() ? max.getAsInt() : 0;
    }

    public int getMaxTaskBandwidth() {
        OptionalInt max = tasks.stream()
                .map(TaskOffering::getTaskSource)
                .mapToInt(TaskSource::getTaskBandwidth)
                .max();
        if (max.isPresent()) return max.getAsInt();
        else return 0;
    }

    @Override
    public int compareTo(TaskBatch<T> otherTaskBatch) {
        if (otherTaskBatch.equals(this)) return 0;
        /** Compare on:
         * 1. Task Bandwidth (intersected workerGrouping)
         * 2. Task size (greater comes first).
         * 3. Number of tasks (fewest comes first)
         */
        int maxBandwidth = getMaxTaskBandwidth();
        int otherBandwidth = otherTaskBatch.getMaxTaskBandwidth();
        if (maxBandwidth != otherBandwidth) {
            return otherBandwidth - maxBandwidth;
        }
        int largestTaskSize = this.getMaxTaskSize();
        int otherLargestTaskSize = otherTaskBatch.getMaxTaskSize();
        if (otherLargestTaskSize !=this.getMaxTaskSize()) {
            return otherLargestTaskSize - largestTaskSize;
        }
        int size = tasks.size();
        int otherSize = otherTaskBatch.tasks.size();
        if (size != otherSize) {
            return size-otherSize;
        }
        return taskBatchID - otherTaskBatch.taskBatchID;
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
        return Objects.hash(taskBatchID);
    }

    @Override
    public String toString() {
        return "TaskBatch{" +
                "TaskSize: " + getMaxTaskSize() +
                "; tasks=" + tasks +
                '}';
    }

    public Set<TaskOffering<T>> getTasks() {
        return new HashSet<>(tasks);
    }

    public int size() {
        return tasks.size();
    }
}
