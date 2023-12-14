package com.futuredyme.Data.HungarianAuction.Method;

import java.util.Set;

public interface CostMatrixWorkerGroupings<T> {
    boolean checkRowsAndColumnsAreViable();

    int getId();

    double getAssignmentCost(Assignment<T> assignment);

    CostMatrixWorkerGroupings<T> cloneMatrix();

    void computeMarginalTaskCosts();

    boolean applyMinimumCrossings();

    boolean modifyCostsByLowestUncrossedValue();

    Set<Assignment<T>> getAssignments();

    void overrideAssignmentCost(Assignment<T> invalidAssignment, double cost);

    double getSumOfAssignments();
}
