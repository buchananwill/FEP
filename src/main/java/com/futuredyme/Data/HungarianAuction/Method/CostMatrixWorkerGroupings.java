package com.futuredyme.Data.HungarianAuction.Method;

import com.futuredyme.Data.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.Set;

public interface CostMatrixWorkerGroupings<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {
    boolean checkRowsAndColumnsAreViable();

    int getId();

    double getAssignmentCost(Assignment<T, W> assignment);

    CostMatrixWorkerGroupings<T, W> cloneMatrix();

    void computeMarginalTaskCosts();

    boolean applyMinimumCrossings();

    boolean modifyCostsByLowestUncrossedValue();

    Set<Assignment<T, W>> getAssignments();

    void overrideAssignmentCost(Assignment<T, W> invalidAssignment, double cost);

    double getSumOfAssignments();
}
