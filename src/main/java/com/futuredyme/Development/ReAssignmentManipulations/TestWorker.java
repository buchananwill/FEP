package com.futuredyme.Development.ReAssignmentManipulations;

import com.futuredyme.Data.HungarianAuction.Elements.TaskCost;
import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class TestWorker implements WorkerGrouping<Integer> {
    
    private static final AtomicInteger workerCounter = new AtomicInteger();
    
    private final int id;
    private final String workerName;

    @Override
    public String toString() {
        return "TestWorker{" +
                "id=" + id +
                ", workerName='" + workerName + '\'' +
                '}';
    }

    public TestWorker() {
        id = workerCounter.getAndIncrement();
        workerName = AssignmentTestWorkers.values()[id].toString();
    }

    @Override
    public int hashCode() {
        return id;
    }

    @Override
    public Set<Worker<Integer>> getWorkerUnits() {
        return null;
    }

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public TaskCost calculateMaxWorkerCost(TaskRequest<Integer> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<Integer> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<Integer> taskRequest) {
        int taskBandwidth = taskRequest.getTaskSource().getTaskBandwidth();
        double v = AssignmentCostLists.COST_LIST_ARRAY[this.id][taskBandwidth];
        return new TaskCost(v);
    }
}
