package com.futuredyme.Data.HungarianAuction;

import java.util.*;

/**
 * Responsible for the decision of which worker to allocate to which task, on the basis of their stated fee.
 * */

public class HungarianAllocator<T> {
    private final CostMatrix<T> absoluteCostMatrix;
    private final CostMatrix<T> relativeCostMatrix;
    private final List<Worker<T>> workers;
    private final List<TaskOffering<T>> taskOfferings;

    private final Set<Worker<T>> unassignedWorkers = new HashSet<>();

    private final Set<TaskOffering<T>> unassignedTasks = new HashSet<>();

    public Map<TaskOffering<T>, Worker<T>> getAssignedTasks() {
        Map<TaskOffering<T>, Worker<T>> realAssignments = new HashMap<>();

        assignedTasks.keySet()
                .stream()
                .filter(key -> !key.getClass().equals(DoNothingTask.class))
                .forEach(key -> realAssignments.put(key, assignedTasks.get(key)));

        return Collections.unmodifiableMap(realAssignments);
    }

    private final Map<TaskOffering<T>, Worker<T>> assignedTasks = new HashMap<>();


    public HungarianAllocator(List<Worker<T>> workers, List<TaskOffering<T>> taskOfferings) {
        this.workers = workers;
        this.taskOfferings = taskOfferings;
        unassignedWorkers.addAll(workers);
        unassignedTasks.addAll(taskOfferings);

//        * 1. Iterate through each task, asking the list of workers for their price. DONE
        computeBaseCosts();

//        * 2. If any tasks can only be performed by a single worker, assign those, and remove the worker from the pool. DONE
//        * 3. Continue to repeat step 2 until a complete pass is made with no assignments. DONE
        removeSingleWorkerTasks();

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
        int extraTasksNeeded = unassignedWorkers.size() - unassignedTasks.size();
        List<DoNothingTask<T>> extraTasks = new ArrayList<>();
        for (int i = 0; i < extraTasksNeeded; i++) {
            extraTasks.add(new DoNothingTask<>(unassignedTasks.stream().findAny().get().getTaskSize()));
        }
        extraTasks.forEach(t -> t.tenderCosts(unassignedWorkers));
        unassignedTasks.addAll(extraTasks);

    }

    private void removeSingleWorkerTasks() {
        boolean checkForSingleWorkers = true;
        while (checkForSingleWorkers) {
            checkForSingleWorkers=false;
            ArrayList<TaskOffering<T>> taskCache = new ArrayList<>(unassignedTasks);
            for (TaskOffering<T> task:taskCache
                 ) {
                if (task.countAvailableWorkers()==1) {
                    assignUniqueWorkerBid(task);
                    checkForSingleWorkers=true;
                }
            }
        }
    }

    private void assignUniqueWorkerBid(TaskOffering<T> task) {
        Map<Worker<T>, TaskCost> workerMap = task.getWorkerMap();
        Worker<T> singleWorker = workerMap.keySet().stream().findFirst().get();
        assignTask(task, singleWorker);
    }

    private void assignTask(TaskOffering<T> task, Worker<T> tWorker) {
        assignedTasks.put(task, tWorker);
        unassignedTasks.remove(task);
        unassignedWorkers.remove(tWorker);

        for (TaskOffering<T> taskOffering:unassignedTasks
             ) {
            taskOffering.removeWorkerOffer(tWorker);
        }
    }

    private void computeBaseCosts() {

        for (TaskOffering<T> offering:unassignedTasks
             ) {
           offering.tenderCosts(unassignedWorkers);
        }
    }

    private CostMatrix<T> computeCostMatrix() {
        return new CostMatrix<>(
                this.unassignedWorkers.stream().toList(),
                this.unassignedTasks.stream().toList()
        );
    }

}
