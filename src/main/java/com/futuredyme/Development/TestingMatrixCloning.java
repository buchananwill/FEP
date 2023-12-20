package com.futuredyme.Development;

import com.futuredyme.Data.HungarianAuction.Method.CostMatrixWorkerGroupingArrays;
import com.futuredyme.Data.HungarianAuction.Method.CostMatrixWorkerGroupings;
import com.futuredyme.Development.ReAssignmentManipulations.AssignmentCostLists;
import com.futuredyme.Development.ReAssignmentManipulations.TestTask;
import com.futuredyme.Development.ReAssignmentManipulations.TestWorker;

public class TestingMatrixCloning {
    public static void main(String[] args) {



        CostMatrixWorkerGroupingArrays<TestTask, TestWorker> originalMatrix = AssignmentCostLists.getTestCostMatrix();
        CostMatrixWorkerGroupings<TestTask, TestWorker> clonedMatrix = originalMatrix.cloneMatrix();
        System.out.println("Are the matrices equal?" + originalMatrix.equals(clonedMatrix));

        originalMatrix.computeMarginalTaskCosts();
//        clonedMatrix.computeMarginalTaskCosts();

        AssignmentCostLists.solveMatrix(originalMatrix);

        System.out.println(originalMatrix.getAssignments());


    }

}
