package com.futuredyme.Development;

import com.futuredyme.Data.HungarianAuction.Elements.Assignment;
import com.futuredyme.Data.HungarianAuction.Elements.TaskOffering;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.Process.HungarianGroupingAllocator;
import com.futuredyme.Development.ReAssignmentManipulations.TestTask;
import com.futuredyme.Development.ReAssignmentManipulations.TestWorker;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class UnitTest2 {
    public static void main(String[] args) {

        List<TestWorker> list1 = new ArrayList<>(Stream.generate(TestWorker::new).limit(5).toList());
        List<TestTask> list2 = Stream.generate(TestTask::new).limit(5).toList();

        List<WorkerGrouping<Integer>> workerGroupings = new ArrayList<>();
        list1.sort(Comparator.comparingInt(TestWorker::hashCode));
        list1.forEach(workerGroupings::add);
        List<TaskOffering<Integer>> taskList = new ArrayList<>(list2.stream().map(TestTask::getLargestUnallocatedTask).toList());

        for (TestWorker testWorker : list1) {
            System.out.println(testWorker);
        }

        for (TestTask testTask : list2) {
            System.out.println(testTask);
        }

        HungarianGroupingAllocator<Integer> initialAssignment = new HungarianGroupingAllocator<>(workerGroupings, taskList, 1);

        initialAssignment.applyAlgorithm();

        Set<Assignment<Integer>> assignedTasks = initialAssignment.getAssignedTasks();

        Map.Entry<Assignment<Integer>, Double> assignmentDoubleEntry = assignedTasks.stream().collect(Collectors.toMap(
                Function.identity(),
                initialAssignment::sumRowAndColumnForAssignment
        )).entrySet().stream().min(Map.Entry.comparingByValue()).orElseThrow();

        HungarianGroupingAllocator<Integer> secondBestSolution = null;
        Assignment<Integer> assignmentToInvalidate = null;

        /* TODO! Turn this code into the algorithm that picks the next solution to try.
        * */

        for (int i = 0; i < list1.size(); i++) {

            WorkerGrouping<Integer> invalidWorker = list1.get(i);
            TaskOffering<Integer> invalidTask = null;
            for (int j = 0; j < list2.size(); j++) {
                invalidTask = taskList.get(j);
                if (invalidWorker.calculateTotalCost(invalidTask).getFinalValue() == 0) break;
            }
            Assignment<Integer> invalidTest = new Assignment<>(invalidTask, invalidWorker);

            HungarianGroupingAllocator<Integer> alternativeAssignment = new HungarianGroupingAllocator<>(workerGroupings, taskList, 1);

            alternativeAssignment.addUnviableAssignmentSet(Set.of(invalidTest));
            alternativeAssignment.applyAlgorithm();
            Set<Assignment<Integer>> reassignedTasks = alternativeAssignment.getAssignedTasks();
            double sumOfAssignmentCosts = alternativeAssignment.getSumOfAssignmentCosts();
            double sumOfCurrentSecondBest = secondBestSolution == null ? Double.POSITIVE_INFINITY : secondBestSolution.getSumOfAssignmentCosts();
            if (sumOfAssignmentCosts < sumOfCurrentSecondBest) {
                secondBestSolution = alternativeAssignment;
                assignmentToInvalidate = invalidTest;
            }
            System.out.println("Invalid assignment on this round: ");
            System.out.println(invalidTest);
            System.out.println("Leading to alternative cost: ");
            System.out.println(sumOfAssignmentCosts);
            reassignedTasks.forEach(System.out::println);
        }

        assert secondBestSolution != null;
        System.out.println(" \n \n Winning solution with one assignment void: ");
        secondBestSolution.getAssignedTasks().forEach(System.out::println);
        System.out.println(" \n Invalidated assignment: ");
        System.out.println(assignmentToInvalidate);
        System.out.println(secondBestSolution.getSumOfAssignmentCosts());


    }


}
