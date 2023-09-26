package com.futuredyme.Development;

import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.Process.CostMatrixWorkerGroupings;
import com.futuredyme.Development.ReAssignmentManipulations.TestTask;
import com.futuredyme.Development.ReAssignmentManipulations.TestWorker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;

public class TestingMatrixCloning {
    public static void main(String[] args) {
        List<TestWorker> list1 = new ArrayList<>(Stream.generate(TestWorker::new).limit(5).toList());
        List<TestTask> list2 = Stream.generate(TestTask::new).limit(5).toList();

        List<WorkerGrouping<Integer>> workerGroupings = new ArrayList<>();
        list1.sort(Comparator.comparingInt(TestWorker::hashCode));
        list1.forEach(workerGroupings::add);
        List<TaskRequest<Integer>> taskList = new ArrayList<>(list2.stream().map(TestTask::getLargestUnallocatedTask).toList());

        for (TestWorker testWorker : list1) {
            System.out.println(testWorker);
        }

        for (TestTask testTask : list2) {
            System.out.println(testTask);
        }

        taskList.forEach(integerTaskRequest -> {
            integerTaskRequest.tenderGroupingCosts(new HashSet<>(workerGroupings));
            });


        CostMatrixWorkerGroupings<Integer> originalMatrix = new CostMatrixWorkerGroupings<>(workerGroupings, taskList);
        CostMatrixWorkerGroupings<Integer> clonedMatrix = originalMatrix.cloneMatrix();
        System.out.println("Are the matrices equal?" + originalMatrix.equals(clonedMatrix));

        originalMatrix.computeMarginalTaskCosts();
//        clonedMatrix.computeMarginalTaskCosts();

        boolean searchContinues = true;
        boolean minimumCrossingsAchieved = false;
        while(searchContinues) {
            minimumCrossingsAchieved = originalMatrix.applyMinimumCrossings();
            if (!minimumCrossingsAchieved) {
                originalMatrix.modifyCostsByLowestUncrossedValue();
            } else searchContinues = false;
        }

        System.out.println(originalMatrix.getAssignments());


    }
}
