package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Utils.CartesianProduct;
import com.futuredyme.Utils.RecursiveCombinatorialGenerator;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Responsible for the decision of which worker to allocate to which task, on the basis of their stated fee.
 * */

public class HungarianGroupingAllocator<T> {
    private CostMatrixWorkerGroupings<T> bestCostMatrix;
    private CostMatrixWorkerGroupings<T> activeCostMatrix;
    private final List<WorkerGrouping<T>> workers;
    private final List<TaskOffering<T>> taskOfferings;
    private final int taskSize;

    private final Set<WorkerGrouping<T>> unassignedWorkerGroupings = new HashSet<>();

    private final Set<TaskOffering<T>> unassignedTasks = new HashSet<>();
    private final Set<Assignment<T>> confirmedAssignmentSet = new HashSet<>();

    private final List<Set<Assignment<T>>> invalidAssignmentCombinations = new ArrayList<>();
    private final List<ProtectedWorkers<T>> protectedWorkersList = new ArrayList<>();
    private boolean useInvalidAssignmentCombinatorial = false;
    private boolean useProtectedWorkersCombinatorial = false;
    private final List<CostMatrixWorkerGroupings<T>> invalidMatrices = new ArrayList<>();

    private CartesianProduct<Assignment<T>> cartesianProductGenerator;
    private CartesianProduct<Set<WorkerGrouping<T>>> cartProdProtectWorkers;


    public HungarianGroupingAllocator(List<WorkerGrouping<T>> workers, List<TaskOffering<T>> taskOfferings, int taskSize) {
        this.workers = Collections.unmodifiableList(workers);
        this.taskOfferings = Collections.unmodifiableList(taskOfferings);
        this.taskSize = taskSize;
        unassignedWorkerGroupings.addAll(workers);
        unassignedTasks.addAll(taskOfferings);

//        * 1. Iterate through each task, asking the list of workerGrouping for their price. DONE
        computeBaseCosts();

//        * 2. If any tasks can only be performed by a single worker, assign those, and remove the worker from the pool. DONE
//        * 3. Continue to repeat step 2 until a complete pass is made with no assignments. DONE
        removeSingleWorkerGroupingTasks();

//        * 4. Adding the remaining tasks to a pool. DONE (It's whatever is left in the set.)
//        * 5. Create a pool of workerGrouping. DONE (Same as above.)

//        * 6. If there are more workerGrouping than tasks, add additional tasks which will have a cost of zero. DONE.
        addDoNothingTasks();

//        * 7. Create an active matrix from these two pools.
        this.activeCostMatrix = computeCostMatrix();
        this.activeCostMatrix.computeMarginalTaskCosts();
        this.bestCostMatrix = activeCostMatrix;

    }

    public void applyAlgorithm() {
        //        * 8. Apply the algorithm.
        applyHungarianAlgorithm();

//        * 9. Get assignments from the relative cost matrix, add them to the assignedTasks map.
        confirmAssignments();
    }

    private void confirmAssignments() {
        Set<Assignment<T>> assignments = bestCostMatrix.getAssignments();
        for (Assignment<T> assignment :
                assignments) {
            TaskOffering<T> task = assignment.task();
            if (confirmedAssignmentSet.stream().noneMatch(assignmentAlreadyConfirmed -> assignmentAlreadyConfirmed.task().equals(task))) {
                confirmedAssignmentSet.add(assignment);
            }
        }
    }

    private void findRecursiveSolution() {
        if (useProtectedWorkersCombinatorial && useInvalidAssignmentCombinatorial) throw new IllegalStateException("Too many constraints for current algorithm");


        if (useInvalidAssignmentCombinatorial) {
        CartesianProduct<Assignment<T>> generator;
            // Initialise the generator if this is the first method call.
            if (this.cartesianProductGenerator == null) {
                List<List<Assignment<T>>> listList = this.invalidAssignmentCombinations.stream()
                        .map(setOfInvalidAssignments -> setOfInvalidAssignments.stream().toList())
                        .toList();
                this.cartesianProductGenerator = new CartesianProduct<>(listList);
            }
            System.out.println("Overriding and repeating...");

            // Pull in the generator as a local variable.
            generator = this.cartesianProductGenerator;

            this.invalidMatrices.add(this.activeCostMatrix);
            this.activeCostMatrix = computeCostMatrix();
            activeCostMatrix.computeMarginalTaskCosts();


            // Use a cartesian product to check which of the valid assignment options is optimal.
            while (generator.hasNextList()) {
                List<Assignment<T>> nextList = generator.getNextList();
                nextList.forEach(invalidAssignment ->
                        activeCostMatrix.overrideAssignmentCost(invalidAssignment, Double.POSITIVE_INFINITY)
                );
                applyHungarianAlgorithm();

            }
        }

        if (useProtectedWorkersCombinatorial) {
            CartesianProduct<Set<WorkerGrouping<T>>> generator;
            // Initialise the generator if this is the first method call.
            if (this.cartProdProtectWorkers == null) {
                RecursiveCombinatorialGenerator<WorkerGrouping<T>> protectedWorkersRecursiveCombinatorialGenerator = new RecursiveCombinatorialGenerator<>();
                List<List<Set<WorkerGrouping<T>>>> protectionMatrix = new ArrayList<>();
                for (ProtectedWorkers<T> protectedWorkers:
                        protectedWorkersList) {
                    int numberToRemove = protectedWorkers.protectedWorkerGroupings().size() - protectedWorkers.allocationLimit();
                    Deque<WorkerGrouping<T>> workerGroupings = new ArrayDeque<>(protectedWorkers.protectedWorkerGroupings());
                    List<Set<WorkerGrouping<T>>> listOfSets = protectedWorkersRecursiveCombinatorialGenerator.generateCombinatorialViaRecursion(workerGroupings, numberToRemove).stream().toList();
                    protectionMatrix.add(listOfSets);
                }

                this.cartProdProtectWorkers = new CartesianProduct<>(protectionMatrix);
                this.invalidMatrices.add(this.activeCostMatrix);
            }
            System.out.println("Overriding and repeating...");

            // Pull in the generator as a local variable.
            generator = this.cartProdProtectWorkers;

            if (!generator.hasNextList())
                throw new IllegalStateException("Run out of assignments combinations without success");

            Set<Worker<T>> tryWithoutTheseWorkers = generator.getNextList().stream().flatMap(Set::stream).map(WorkerGrouping::getWorkerUnits).flatMap(Set::stream).collect(Collectors.toSet());

            unassignedWorkerGroupings.clear();
            unassignedWorkerGroupings.addAll(workers);
            unassignedWorkerGroupings.removeAll(confirmedAssignmentSet.stream().map(Assignment::workerGrouping).collect(Collectors.toSet()));
            unassignedWorkerGroupings.removeIf(workerGrouping -> {
                if (workerGrouping instanceof DomainProxy<T> proxy) {
                    return tryWithoutTheseWorkers.containsAll(proxy.getWorkerUnits());
                }
                else return tryWithoutTheseWorkers.containsAll(workerGrouping.getWorkerUnits());
            });
            int workersOmitted = protectedWorkersList.stream().map(ProtectedWorkers::claimants).collect(Collectors.toSet()).size();
            Set<TaskOffering<T>> doNothingTasks = unassignedTasks.stream()
                    .filter(taskOffering -> taskOffering.getClass() == DoNothingTask.class)
                    .limit(workersOmitted)
                    .collect(Collectors.toSet());
            unassignedTasks.removeAll(doNothingTasks);



            this.activeCostMatrix = computeCostMatrix();
            activeCostMatrix.computeMarginalTaskCosts();

            applyHungarianAlgorithm();

            }


    }

    private void checkForInvalidAssignments() {
        Set<Assignment<T>> assignments = activeCostMatrix.getAssignments();

        List<Set<Assignment<T>>> list = invalidAssignmentCombinations.stream()
                .filter(assignments::containsAll)
                .toList();

        if (!list.isEmpty()) {
            useInvalidAssignmentCombinatorial = true;
            bestCostMatrix = null;
        }
        else useInvalidAssignmentCombinatorial = false;
    }

    public Set<Assignment<T>> getAssignedTasks() {
        return confirmedAssignmentSet
                .stream()
                .filter(assignment -> !assignment.task().getClass().equals(DoNothingTask.class))
                .collect(Collectors.toUnmodifiableSet());
    }

    public void addUnviableAssignmentSet(Set<Assignment<T>> invalidSet) {
        invalidAssignmentCombinations.add(invalidSet);
    }

    public void removeInvalidAssignmentSet(Set<Assignment<T>> invalidSet){
        invalidAssignmentCombinations.remove(invalidSet);
    }

    private void applyHungarianAlgorithm() {

        while(true) {

//        1. Find minimum crossings needed to cross all zeros and compare with size.
            if (activeCostMatrix.applyMinimumCrossings()) {
                // 4. Check all the assignments are valid as a set. TODO There may be a back door here where it can flip between these states...
                checkForInvalidAssignments();
                checkForProtectedGroupingViolation();
                if(useInvalidAssignmentCombinatorial || useProtectedWorkersCombinatorial) {
                    // If there are some, recurse.
                    findRecursiveSolution();
                } else {
                    // If there are no clashes in this matrix, check whether the current matrix is an improvement on the best.
                    double sumOfAssignmentsActive = activeCostMatrix.getSumOfAssignments();
                    double sumOfAssignmentsBest = bestCostMatrix == null ? Double.POSITIVE_INFINITY : bestCostMatrix.getSumOfAssignments();
                    if (sumOfAssignmentsActive < sumOfAssignmentsBest)
                        bestCostMatrix = activeCostMatrix;
                }
                return;
            }

//        2. Assuming solution not reached, find the lowest value that isn't crossed out, and...
//        3. Subtract this value from all the uncrossed values, and add it to any doubly crossed values.
            activeCostMatrix.modifyCostsByLowestUncrossedValue();
        }
    }

    private void checkForProtectedGroupingViolation() {
        Set<Assignment<T>> proposedAssignments = new HashSet<>(activeCostMatrix.getAssignments());
        Set<Assignment<T>> assignmentsWithProxiesMappedBack = proposedAssignments.stream().map(proposedAssignment ->
        {
            TaskOffering<T> task = proposedAssignment.task();
            WorkerGrouping<T> tWorkerGrouping = proposedAssignment.workerGrouping();
            if (tWorkerGrouping instanceof DomainProxy<T> domainProxy)
                tWorkerGrouping = domainProxy.getOptimalWorkerGrouping(task);
            return new Assignment<>(task, tWorkerGrouping);
        }).collect(Collectors.toSet());
        // Filter out the protected assignments that safely assigned in this allocation round.
        confirmProtectedAssignments(assignmentsWithProxiesMappedBack);

        if (protectedWorkersList.isEmpty() || assignmentsWithProxiesMappedBack.isEmpty()) return;

        // Check if the proposed assignments that remain violate the remaining protections.
        for (ProtectedWorkers<T> protectedGrouping:
                protectedWorkersList) {
            int allocationLimit = protectedGrouping.allocationLimit();
            Set<WorkerGrouping<T>> protectedWorkersForAssignment = new HashSet<>(protectedGrouping.protectedWorkerGroupings());
            protectedWorkersForAssignment.retainAll(assignmentsWithProxiesMappedBack.stream().map(Assignment::workerGrouping).collect(Collectors.toSet()));

            // We only need to find a single violation of the protected allocation limit to be worth running a recursive combinatorial check.
            if (protectedWorkersForAssignment.size() > allocationLimit) {
                useProtectedWorkersCombinatorial = true;
                bestCostMatrix = null;
                return;
            }
        }
        useProtectedWorkersCombinatorial = false;
    }

    private void confirmProtectedAssignments(Set<Assignment<T>> proposedAssignments) {
        // Somewhere to cache the assignments we have safely confirmed.
        Set<Assignment<T>> confirmedAssignments = new HashSet<>();

        // Somewhere to cache the claimant sets that are emptied.
        Set<ProtectedWorkers<T>> emptyClaimantSets = new HashSet<>();

        // Somewhere to cache the claimant sets that need updating
        Map<ProtectedWorkers<T>, ProtectedWorkers<T>> updatedProtectionsMap = new HashMap<>();

        // Compare all the assignments with all the protected groups, and confirm the safe ones.
        for (ProtectedWorkers<T> tProtectedWorkers : protectedWorkersList) {
            Set<TaskSource<T>> claimants = tProtectedWorkers.claimants();
            Set<WorkerGrouping<T>> protectedGroupingSet = tProtectedWorkers.protectedWorkerGroupings();
            for (Assignment<T> tAssignment : proposedAssignments) {
                TaskSource<T> taskSource = tAssignment.task().getTaskSource();
                WorkerGrouping<T> tWorkerGrouping = tAssignment.workerGrouping();
                if (claimants.contains(taskSource) && protectedGroupingSet.contains(tWorkerGrouping)) {
                    assignTask(tAssignment.task(), tWorkerGrouping);
                    confirmedAssignments.add(tAssignment);
                    claimants.remove(taskSource);
                    protectedGroupingSet.remove(tWorkerGrouping);

                    // Map an updated version of the protection group:
                    updatedProtectionsMap.put(tProtectedWorkers, new ProtectedWorkers<>(protectedGroupingSet, claimants));

                }
            }
            // Cache the protected sets that are fully resolved.
            if (claimants.isEmpty()) {
                emptyClaimantSets.add(tProtectedWorkers);
                updatedProtectionsMap.remove(tProtectedWorkers);
            }

        }
        // Update any protected groupings are modified but still on alert.
        updatedProtectionsMap.forEach(((oldProtectedGroup, updatedProtectedGroup) -> {
                    protectedWorkersList.remove(oldProtectedGroup);
                    protectedWorkersList.add(updatedProtectedGroup);
                })
        );

        // Clean up the ones that are fully resolved.
        protectedWorkersList.removeAll(emptyClaimantSets);

        // Clean up this round of proposed assignments before we check for violations.
        proposedAssignments.removeAll(confirmedAssignments);
    }

    private void addDoNothingTasks() {
        int extraTasksNeeded = unassignedWorkerGroupings.size() - unassignedTasks.size();
        List<DoNothingTask<T>> extraTasks = new ArrayList<>();

        for (int i = 0; i < extraTasksNeeded; i++) {
            extraTasks.add(new DoNothingTask<>(taskSize));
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
        WorkerGrouping<T> singleWorkerGrouping = workerMap.keySet().stream().findFirst().orElseThrow();
        assignTask(task, singleWorkerGrouping);
    }

    private void assignTask(TaskOffering<T> task, WorkerGrouping<T> tWorkerGrouping) {
        confirmedAssignmentSet.add(new Assignment<>(task, tWorkerGrouping));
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

        for (TaskOffering<T> unassignedTask : unassignedTasks) {
            if (unassignedTask.noFiniteCostOffered()) {
                unassignedTask.tenderGroupingCosts(unassignedWorkerGroupings);
                throw new IllegalStateException("Run out of workerGrouping able to fulfill these tasks.");
            }
        }
    }

    private CostMatrixWorkerGroupings<T> computeCostMatrix() {
        return new CostMatrixWorkerGroupings<>(
                this.unassignedWorkerGroupings.stream().toList(),
                this.unassignedTasks.stream().toList()
        );
    }

    public void addProtectedWorkers(Set<ProtectedWorkers<T>> protectedWorkersSet) {
        if (protectedWorkersSet==null) return;
        this.protectedWorkersList.addAll(protectedWorkersSet);
    }

    public double getSumOfAssignmentCosts() {
        return bestCostMatrix.getSumOfAssignments();
    }

    public double sumRowAndColumnForAssignment(Assignment<T> assignment) {
        double sum = 0D;
        TaskOffering<T> task = assignment.task();
        WorkerGrouping<T> tWorkerGrouping = assignment.workerGrouping();
        for (WorkerGrouping<T> worker : workers) {
            sum += task.getCost(worker);
        }
        for (TaskOffering<T> taskOffering : taskOfferings) {
            if (taskOffering == task) continue;
            sum += taskOffering.getCost(tWorkerGrouping);
        }
        return sum;
    }

}
