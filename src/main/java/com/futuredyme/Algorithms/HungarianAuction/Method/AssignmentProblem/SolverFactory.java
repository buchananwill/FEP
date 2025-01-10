package com.futuredyme.Algorithms.HungarianAuction.Method.AssignmentProblem;

import com.futuredyme.Algorithms.HungarianAuction.Method.AssignmentProblemSolver;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.List;

public class SolverFactory {

    public static <T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> AssignmentProblemSolver<T,W> create(List<WorkerGrouping<T, W>> workers, List<TaskRequest<T, W>> taskRequests, int taskSize) {
        if (taskRequests.size() == 1) {
            return new SingletonAssignmentSolver<>(taskRequests.get(0), workers, taskSize);
        } else {
            return new CostMatrixSolver<>(workers, taskRequests, taskSize);

        }
    }
}
