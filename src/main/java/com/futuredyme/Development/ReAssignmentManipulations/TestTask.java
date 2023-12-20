package com.futuredyme.Development.ReAssignmentManipulations;

import com.futuredyme.Data.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class TestTask implements TaskSource<TestTask, TestWorker> {

    private final static AtomicInteger taskSourceCounter = new AtomicInteger();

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
    public void receiveWorkerGrouping(WorkerGrouping<TestTask, TestWorker> workerGrouping, EntryToken<TestTask, TestWorker> entryToken) {

    }

    @Override
    public List<EntryToken<TestTask, TestWorker>> getUnfulfilledTokens() {
        return null;
    }


    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return false;
    }

    @Override
    public void recallWorkerGrouping(WorkerGrouping<TestTask, TestWorker> workerGrouping, EntryToken<TestTask, TestWorker> entryToken) {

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

    @Override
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
    public void rebateToken(EntryToken<TestTask, TestWorker> entryToken) {

    }

    @Override
    public List<TestTask> getNodeLinks() {
        return List.of(this);
    }
}
