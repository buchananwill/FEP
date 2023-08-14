package com.futuredyme.Data.HungarianAuction;

import java.util.*;

/**
 * Responsible for the decision of which worker to allocate to which task, on the basis of their stated fee.
 * */

public class HungarianGroupingAllocator<T> {
    private final CostMatrixWorkerGroupings<T> absoluteCostMatrix;
    private final CostMatrixWorkerGroupings<T> relativeCostMatrix;
    private final List<WorkerGrouping<T>> workers;
    private final List<TaskOffering<T>> taskOfferings;

    private final Set<WorkerGrouping<T>> unassignedWorkerGroupings = new HashSet<>();

    private final Set<TaskOffering<T>> unassignedTasks = new HashSet<>();

    public Map<TaskOffering<T>, WorkerGrouping<T>> getAssignedTasks() {
        Map<TaskOffering<T>, WorkerGrouping<T>> realAssignments = new HashMap<>();

        assignedTasks.keySet()
                .stream()
                .filter(key -> !key.getClass().equals(DoNothingTask.class))
                .forEach(key -> realAssignments.put(key, assignedTasks.get(key)));

        return Collections.unmodifiableMap(realAssignments);
    }

    private final Map<TaskOffering<T>, WorkerGrouping<T>> assignedTasks = new HashMap<>();


    public HungarianGroupingAllocator(List<WorkerGrouping<T>> workers, List<TaskOffering<T>> taskOfferings) {
        this.workers = workers;
        this.taskOfferings = taskOfferings;
        unassignedWorkerGroupings.addAll(workers);
        unassignedTasks.addAll(taskOfferings);

//        * 1. Iterate through each task, asking the list of workers for their price. DONE
        computeBaseCosts();

//        * 2. If any tasks can only be performed by a single worker, assign those, and remove the worker from the pool. DONE
//        * 3. Continue to repeat step 2 until a complete pass is made with no assignments. DONE
        removeSingleWorkerGroupingTasks();

//        * 4. Adding the remaining tasks to a pool. DONE (It's whatever is left in the set.)
//        * 5. Create a pool of workers. DONE (Same as above.)

//        * 6. If there are more workers than tasks, add additional tasks which will have a cost of zero. DONE.
        addDoNothingTasks();

//        * 7. Create the absolutCostMatrix and relativeCostMatrix from these two pools.
        this.absoluteCostMatrix = computeCostMatrix();
        this.relativeCostMatrix = computeCostMatrix();

//        * 8. Apply the algorithm.
        applyHungarianAlgorithm();

//        * 9. Get assignments from the relative cost matrix, add them to the assignedTasks map.
        assignedTasks.putAll(relativeCostMatrix.getAssignments());
    }

    private void applyHungarianAlgorithm() {
//        1. For each column, subtract the lowest value from every value.
            relativeCostMatrix.computeMarginalTaskCosts();

        while(true) {

//        2. Find minimum crossings needed to cross all zeros and compare with size.
            if (relativeCostMatrix.applyMinimumCrossings()) return;

//        3. Assuming solution not reached, find the lowest value that isn't crossed out, and...
//        4. Subtract this value from all the uncrossed values, and add it to any doubly crossed values.
            relativeCostMatrix.modifyCostsByLowestUncrossedValue();
        }
    }

    private void addDoNothingTasks() {
        int extraTasksNeeded = unassignedWorkerGroupings.size() - unassignedTasks.size();
        List<DoNothingTask<T>> extraTasks = new ArrayList<>();
        for (int i = 0; i < extraTasksNeeded; i++) {
            extraTasks.add(new DoNothingTask<>());
        }
        extraTasks.forEach(t -> t.tenderGroupingCosts(unassignedWorkerGroupings));
        unassignedTasks.addAll(extraTasks);

    }

    private void removeSingleWorkerGroupingTasks() {
        boolean checkForSingleWorkerGroupings = true;
        while (checkForSingleWorkerGroupings) {
            checkForSingleWorkerGroupings=false;
            ArrayList<TaskOffering<T>> taskCache = new ArrayList<>(unassignedTasks);
            for (TaskOffering<T> task:taskCache
                 ) {
                if (task.countAvailableWorkerGroupings()==1) {
                    assignUniqueWorkerGroupingBid(task);
                    checkForSingleWorkerGroupings=true;
                }
            }
        }
    }

    private void assignUniqueWorkerGroupingBid(TaskOffering<T> task) {
        Map<WorkerGrouping<T>, TaskCost> workerMap = task.getWorkerGroupingMap();
        WorkerGrouping<T> singleWorkerGrouping = workerMap.keySet().stream().findFirst().get();
        assignTask(task, singleWorkerGrouping);
    }

    private void assignTask(TaskOffering<T> task, WorkerGrouping<T> tWorkerGrouping) {
        assignedTasks.put(task, tWorkerGrouping);
        unassignedTasks.remove(task);
        unassignedWorkerGroupings.remove(tWorkerGrouping);

        for (TaskOffering<T> taskOffering:unassignedTasks
             ) {
            taskOffering.removeWorkerGroupingOffer(tWorkerGrouping);
        }
    }

    private void computeBaseCosts() {

        for (TaskOffering<T> offering:unassignedTasks
             ) {
           offering.tenderGroupingCosts(unassignedWorkerGroupings);
        }
    }

    private CostMatrixWorkerGroupings<T> computeCostMatrix() {
        return new CostMatrixWorkerGroupings<>(
                this.unassignedWorkerGroupings.stream().toList(),
                this.unassignedTasks.stream().toList()
        );
    }

}
