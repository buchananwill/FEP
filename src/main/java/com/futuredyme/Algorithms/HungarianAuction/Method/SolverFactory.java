package com.futuredyme.Algorithms.HungarianAuction.Method;

import com.futuredyme.Algorithms.HungarianAuction.Method.CostMatrix.CostMatrixSolver;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.List;

public class SolverFactory {

    public static <T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> AssignmentProblemSolver<T,W> create(List<WorkerGrouping<T, W>> workers, List<TaskRequest<T, W>> taskRequests, int taskSize) {
        return new CostMatrixSolver<T,W>(workers, taskRequests, taskSize);
    }
}
