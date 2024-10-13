package com.futuredyme.Algorithms.HungarianAuction.Method;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.Set;

public interface CostMatrixInterface<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {
    boolean checkRowsAndColumnsAreViable();

    int getId();

    int getAssignmentCost(Assignment<T, W> assignment);

    CostMatrixInterface<T, W> cloneMatrix();

    void computeMarginalTaskCosts();

    boolean applyMinimumCrossings();

    boolean modifyCostsByLowestUncrossedValue();

    Set<Assignment<T, W>> getAssignments();

    void overrideAssignmentCost(Assignment<T, W> invalidAssignment, int cost);

    int getSumOfAssignments();

    boolean anyNaN();
}
