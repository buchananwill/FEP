package com.futuredyme.Development.ReAssignmentManipulations;

import com.futuredyme.Data.HungarianAuction.Method.CostMatrixWorkerGroupingArrays;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.Method.CostMatrixWorkerGroupings;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;

public class AssignmentCostLists {
    public static final double[][] COST_LIST_ARRAY = {
            {6, 5.2, 16, 19, 5.4},
            {5, 4.4, 14, 18, 17},
            {9, 8, 3.6, 7, 20},
            {4.7, 4.9, 11, 13, 4},
            {10, 12, 5, 4.1, 11}
    };

    public static CostMatrixWorkerGroupingArrays<TestTask, TestWorker> getTestCostMatrix() {
        List<TestWorker> list1 = new ArrayList<>(Stream.generate(TestWorker::new).limit(5).toList());
        List<TestTask> list2 = Stream.generate(TestTask::new).limit(5).toList();

        List<WorkerGrouping<TestTask, TestWorker>> workerGroupings = new ArrayList<>();
        list1.sort(Comparator.comparingInt(TestWorker::hashCode));
        list1.forEach(workerGroupings::add);
        List<TaskRequest<TestTask, TestWorker>> taskList = new ArrayList<>(list2.stream().map(TestTask::getLargestUnallocatedTask).toList());

        for (TestWorker testWorker : list1) {
            System.out.println(testWorker);
        }

        for (TestTask testTask : list2) {
            System.out.println(testTask);
        }

        taskList.forEach(integerTaskRequest -> {
            integerTaskRequest.tenderGroupingCosts(new HashSet<>(workerGroupings));
        });

        return new CostMatrixWorkerGroupingArrays<>(workerGroupings, taskList);
    }

    public static void solveMatrix(CostMatrixWorkerGroupings<TestTask, TestWorker> originalMatrix) {
        boolean searchContinues = true;
        boolean minimumCrossingsAchieved = false;
        while(searchContinues) {
            minimumCrossingsAchieved = originalMatrix.applyMinimumCrossings();
            if (!minimumCrossingsAchieved) {
                originalMatrix.modifyCostsByLowestUncrossedValue();
            } else searchContinues = false;
        }
    }
}
