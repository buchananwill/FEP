package com.futuredyme.Data.HungarianAuction.Method;

import com.futuredyme.Data.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Development.ReAssignmentManipulations.TestTask;
import com.futuredyme.Development.ReAssignmentManipulations.TestWorker;
import com.futuredyme.Utils.ExhuastiveIterativeCombinatorial;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TestingTaskQueueComparator {
    public static void main(String[] args) {

        List<TestWorker> list1 = new ArrayList<>(Stream.generate(TestWorker::new).limit(5).toList());
        List<TestTask> list2 = Stream.generate(TestTask::new).limit(5).toList();

        List<WorkerGrouping<TestTask ,TestWorker>> workerGroupings = new ArrayList<>();
        list1.sort(Comparator.comparingInt(TestWorker::hashCode));
        list1.forEach(workerGroupings::add);
        List<TaskRequest<TestTask ,TestWorker>> taskList = new ArrayList<>(list2.stream().map(TestTask::getLargestUnallocatedTask).toList());

        for (TestWorker testWorker : list1) {
            System.out.println(testWorker);
        }

        for (TestTask testTask : list2) {
            System.out.println(testTask);
        }

        ExhuastiveIterativeCombinatorial<TaskRequest<TestTask ,TestWorker>> taskRequestExhuastiveIterativeCombinatorial = new ExhuastiveIterativeCombinatorial<>(new HashSet<>(taskList));
        LinkedList<TaskBatch<TestTask ,TestWorker>> taskBatches = new LinkedList<>();

        int taskSizeCycle = 0;
        int nestingCycle = 0;

        while (taskRequestExhuastiveIterativeCombinatorial.hasNextCombination()) {
            taskSizeCycle = taskSizeCycle % 3;
            taskSizeCycle++;
            nestingCycle = nestingCycle % 2;
            nestingCycle++;
            taskBatches.add(new TaskBatch<>(taskRequestExhuastiveIterativeCombinatorial.getNextCombination(), nestingCycle, 1));
        }

        PriorityQueue<TaskBatch<TestTask ,TestWorker>> taskBatchPriorityQueue = new PriorityQueue<>(TaskBatch.getComparator());
        taskBatchPriorityQueue.addAll(taskBatches);

        while (!taskBatchPriorityQueue.isEmpty()) {
            System.out.println(taskBatchPriorityQueue.poll());
        }

        HungarianGroupingAllocator<TestTask ,TestWorker> initialAssignment = new HungarianGroupingAllocator<>(workerGroupings, taskList, 1);

        initialAssignment.applyAlgorithm();

        Set<Assignment<TestTask ,TestWorker>> assignedTasks = initialAssignment.getAssignedTasks();

        Map.Entry<Assignment<TestTask ,TestWorker>, Double> assignmentDoubleEntry = assignedTasks.stream().collect(Collectors.toMap(
                Function.identity(),
                initialAssignment::sumRowAndColumnForAssignment
        )).entrySet().stream().min(Map.Entry.comparingByValue()).orElseThrow();

        HungarianGroupingAllocator<TestTask ,TestWorker> secondBestSolution = null;
        Assignment<TestTask ,TestWorker> assignmentToInvalidate = null;

        /* TODO! Turn this code into the algorithm that picks the next solution to try.
         * */
        HungarianGroupingAllocator<TestTask ,TestWorker> alternativeAssignment = new HungarianGroupingAllocator<>(workerGroupings, taskList, 1);
        alternativeAssignment.addUnviableAssignmentSet(assignedTasks);
        List<Double> assignmentCosts = new ArrayList<>();
        assignmentCosts.add(initialAssignment.getSumOfAssignmentCosts());

        boolean allocatorNotFailedYet = true;
        while (allocatorNotFailedYet) {


            allocatorNotFailedYet = alternativeAssignment.applyAlgorithm();
            Set<Assignment<TestTask ,TestWorker>> reassignedTasks = alternativeAssignment.getAssignedTasks();
            if (allocatorNotFailedYet) {
                double sumOfAssignmentCosts = alternativeAssignment.getSumOfAssignmentCosts();
                assignmentCosts.add(sumOfAssignmentCosts);
                alternativeAssignment.addUnviableAssignmentSet(reassignedTasks);

                System.out.println("Leading to alternative cost: ");
                System.out.println(sumOfAssignmentCosts);

                System.out.println("Invalid assignment on the next round: ");
                System.out.println(reassignedTasks);
            }
        }

        assignmentCosts.forEach(System.out::println);




    }
}
