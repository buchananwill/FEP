package com.futuredyme.Development.ReAssignmentManipulations;

import com.futuredyme.Data.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class TestTask implements TaskSource<Integer> {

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
    public void receiveWorkerGrouping(WorkerGrouping<Integer> workerGrouping, EntryToken<Integer> entryToken) {

    }

    @Override
    public List<EntryToken<Integer>> getUnfulfilledTokens() {
        return null;
    }


    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return false;
    }

    @Override
    public void recallWorkerGrouping(WorkerGrouping<Integer> workerGrouping, EntryToken<Integer> entryToken) {

    }

    @Override
    public TaskRequest<Integer> getLargestUnallocatedTask() {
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
    public Set<WorkerDomain<Integer>> getUnusedDomains() {
        return null;
    }

    @Override
    public TaskRequest<Integer> getTaskOfSize(int size) {
        return new TaskRequest<>(this, new EntryToken<>(1));
    }

    @Override
    public void rebateToken(EntryToken<Integer> entryToken) {

    }

    @Override
    public List<Integer> getNodeLinks() {
        return List.of(id);
    }
}
