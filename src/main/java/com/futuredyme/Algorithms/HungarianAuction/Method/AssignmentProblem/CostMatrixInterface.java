package com.futuredyme.Algorithms.HungarianAuction.Method.AssignmentProblem;

import com.futuredyme.Algorithms.HungarianAuction.Method.Assignment;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.Set;

public interface CostMatrixInterface<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {
    boolean checkRowsAndColumnsAreViable();

    int getId();

    double getAssignmentCost(Assignment<T, W> assignment);

    CostMatrixInterface<T, W> cloneMatrix();

    void computeMarginalTaskCosts();

    boolean applyMinimumCrossings();

    boolean modifyCostsByLowestUncrossedValue();

    Set<Assignment<T, W>> getAssignments();

    void overrideAssignmentCost(Assignment<T, W> invalidAssignment, double cost);

    double getSumOfAssignments();

    boolean anyNaN();
}
