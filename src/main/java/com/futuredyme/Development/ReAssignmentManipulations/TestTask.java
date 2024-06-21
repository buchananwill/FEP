package com.futuredyme.Development.ReAssignmentManipulations;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.*;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class TestTask implements TaskSource<TestTask, TestWorker> {

    private final static AtomicInteger taskSourceCounter = new AtomicInteger();

    @Override
    public TestTask unboxSource() {
        return this;
    }

    private final int id;

    private final String name;

    @Override
    public String toString() {
        return "taskName='" + name + '\'';
    }

    public TestTask() {
        id = taskSourceCounter.getAndIncrement();
        name = AssignmentTestTasks.values()[id].toString();
    }

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<TestTask, TestWorker> workerGrouping, @NotNull TaskRequest<TestTask, TestWorker> taskRequest) {

    }


    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return false;
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<TestTask, TestWorker> workerGrouping, @NotNull TaskRequest<TestTask, TestWorker> taskRequest) {

    }

    @Override
    public TaskRequest<TestTask, TestWorker> getLargestUnallocatedTask() {
        return getTaskOfSize(1);
    }

    @Override
    public int getTotalTaskBandwidth() {
        return this.id;
    }

    @Override
    public int getMaxTaskBandwidth() {
        return this.id;
    }

    @Override
    public int getMaxUnallocatedTokenSize() {
        return 0;
    }


    public int countTokensOfSize(int tokenSize) {
        return 0;
    }

    @Override
    public Set<WorkerDomain<TestTask, TestWorker>> getUnusedDomains() {
        return null;
    }

    @Override
    public TaskRequest<TestTask, TestWorker> getTaskOfSize(int size) {
        return new TaskRequest<>(this, new EntryToken<>(1));
    }

    @Override
    public double offerFee(TestWorker workerGrouping, TaskRequest<TestTask, TestWorker> taskRequest) {
        return 0;
    }


    @Override
    public List<TestTask> getNodeLinks() {
        return List.of(this);
    }

    @Override
    public List<EntryToken<TestTask, TestWorker>> getUnusedTokenList() {
        return List.of();
    }
}
