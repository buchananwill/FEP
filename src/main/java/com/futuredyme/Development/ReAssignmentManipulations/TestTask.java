package com.futuredyme.Development.ReAssignmentManipulations;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class TestTask implements TaskSource<Integer> {

    private final static AtomicInteger taskSourceCounter = new AtomicInteger();

    private final int id;

    private final String taskName;

    @Override
    public String toString() {
        return "TestTask{" +
                "id=" + id +
                ", taskName='" + taskName + '\'' +
                '}';
    }

    public TestTask() {
        id = taskSourceCounter.getAndIncrement();
        taskName = AssignmentTestTasks.values()[id].toString();
    }

    @Override
    public void receiveWorkerGrouping(WorkerGrouping<Integer> workerGrouping, EntryToken<Integer> entryToken) {

    }

    @Override
    public List<EntryToken<Integer>> getUnfulfilledTokens() {
        return null;
    }

    @Override
    public void resetTokens(int tokenSize) {

    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return false;
    }

    @Override
    public int getRemainingFeasibleWorkers(List<WorkerGrouping<Integer>> availableGroupings, int tokenSize) {
        return 0;
    }

    @Override
    public boolean workerGroupingIsFeasible(WorkerGrouping<CycleFactory> cycleFactoryWorkerGrouping) {
        return false;
    }

    @Override
    public void recallWorkerGrouping(WorkerGrouping<Integer> workerGrouping, EntryToken<Integer> entryToken) {

    }

    @Override
    public boolean hasEnoughWorkersOfSize(int tokenSize) {
        return false;
    }

    @Override
    public TaskOffering<Integer> getLargestUnallocatedTask() {
        return getTaskOfSize(1);
    }

    @Override
    public int getTaskBandwidth() {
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
    public TaskOffering<Integer> getTaskOfSize(int size) {
        return new TaskOffering<>(this, new EntryToken<>(1));
    }

    @Override
    public void rebateToken(EntryToken<Integer> entryToken) {

    }
}
