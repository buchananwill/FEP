package com.futuredyme.Development.ReAssignmentManipulations;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class TestWorker implements WorkerGrouping<TestTask, TestWorker> {
    private static final AtomicInteger workerCounter = new AtomicInteger();
    private final int id;

    @Override
    public void setScarcityFactor(double scarcityFactor) {

    }
    private final String name;

    public TestWorker() {
        id = workerCounter.getAndIncrement();
        name = AssignmentTestWorkers.values()[id].toString();
    }

    @Override
    public String toString() {
        return "workerName='" + name + '\'';
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public Set<Worker<TestTask, TestWorker>> getWorkers() {
        return null;
    }

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public double getScarcityFactor() {
        return 1;
    }

    @Override
    public TestWorker unboxWorkerGrouping(TaskRequest<TestTask, TestWorker> taskRequest) {
        return this;
    }

    @Override
    public boolean boxedWorkerGroupingIsEqual(TestWorker workerGroup) {
        return this.equals(workerGroup);
    }


    @Override
    public TaskCost calculateMaxWorkerCost(TaskRequest<TestTask, TestWorker> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<TestTask, TestWorker> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<TestTask, TestWorker> taskRequest) {
        int taskBandwidth = taskRequest.getTaskSource().getTotalTaskBandwidth();
        double v = AssignmentCostLists.COST_LIST_ARRAY[this.id][taskBandwidth];
        return new TaskCost(v);
    }
}
