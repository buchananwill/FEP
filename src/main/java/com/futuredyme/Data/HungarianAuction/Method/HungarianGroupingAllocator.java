package com.futuredyme.Data.HungarianAuction.Method;

import com.futuredyme.Data.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Utils.BinSearchCombAdvanced;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <ul>
 * <li>
 *      Responsible for the decision of which worker to allocate to which task, on the basis of their stated fee.
 * </li>
 * <li>
 *      Designed to retain memory of:
 *      <ol>
 *      <li>
 *          Previous allocation decisions that may have proven to be unviable
 *      </li>
 *      <li>
 *          Which combinatorial sets have been disallowed during this search.
 *      </li>
 *      </ol>
 * </li>
 * <li>
 *      Continues its search until it can return a viable assignment or exhausts the entire combinatorial space.
 * </li>
 * </ul>
 */
public class HungarianGroupingAllocator<T extends TaskSource<T, W>, W extends WorkerGrouping<T, W>> {

    private final CostMatrixWorkerGroupings<T, W> initialCostMatrix;
    private final List<WorkerGrouping<T,W>> workers;
    private final List<TaskRequest<T,W>> taskRequests;
    private final int taskSize;
    private final Set<WorkerGrouping<T,W>> unassignedWorkerGroupings = new HashSet<>();
    private final Map<TaskRequest<T,W>, Set<WorkerGrouping<T,W>>> viableAssignmentMap = new HashMap<>();
    private final Set<TaskRequest<T,W>> unassignedTasks = new HashSet<>();
    private final Map<TaskRequest<T,W>, WorkerGrouping<T,W>> uniqueViableAssignments = new HashMap<>();
    private final Set<Assignment<T, W>> confirmedAssignmentSet = new HashSet<>();
    private final Set<Set<Assignment<T, W>>> failedAssignmentBranches;
    private final Set<CostMatrixWorkerGroupings<T, W>> invalidMatrices = new TreeSet<>(Comparator.comparing(CostMatrixWorkerGroupings::getId));
    int solvedMatrices = 0;
    private CostMatrixWorkerGroupings<T, W> activeCostMatrix = null;
    private BinSearchCombAdvanced<Assignment<T, W>> activeCombinatorial = null;
    private AllocationViability viability;

    private int doNothingTaskCount;


    public HungarianGroupingAllocator(List<WorkerGrouping<T,W>> workers, List<TaskRequest<T,W>> taskRequests, int taskSize) {
        this.workers = Collections.unmodifiableList(workers);
        this.taskRequests = Collections.unmodifiableList(taskRequests);
        this.taskSize = taskSize;
        this.failedAssignmentBranches = new TreeSet<>(getAssignmentSetComparator());
        unassignedWorkerGroupings.addAll(workers);
        unassignedTasks.addAll(taskRequests);

//        * 1. Iterate through each task, asking the list of workerGrouping for their price. DONE
        computeBaseCosts();
        removeSingleWorkerGroupingTasks();

        this.initialCostMatrix = computeCostMatrix();

        if (this.viability == AllocationViability.LIVE) {
            this.activeCostMatrix = initialCostMatrix.cloneMatrix();
        }
    }

    private void computeBaseCosts() {
        for (TaskRequest<T,W> taskRequest : unassignedTasks) {
            taskRequest.tenderGroupingCosts(unassignedWorkerGroupings);
            this.mapViableAssignments(taskRequest);
        }

        if (viableAssignmentMap.values().stream().anyMatch(Set::isEmpty)) {
            this.viability = AllocationViability.BASE_COSTS_CONTAINED_INFINITY_COLUMN;
        } else {
            this.viability = AllocationViability.LIVE;
        }

    }

    private CostMatrixWorkerGroupings<T, W> computeCostMatrix() {
        //        * 6. If there are more workerGroupings than tasks, add additional tasks which will have a cost of zero. DONE.
//        TODO needs to safely return a failure if there are more tasks than available workers.
        removeSingleWorkerGroupingTasks();
        if (unassignedTasks.isEmpty()) {
            this.viability = AllocationViability.REAL_TASKS_ALLOCATED;
            return new CostMatrixWorkerGroupingTidy<>(new ArrayList<>(), new ArrayList<>());
        }
        addDoNothingTasks();
        List<WorkerGrouping<T,W>> workerGroupings = new ArrayList<>(this.unassignedWorkerGroupings);
        List<TaskRequest<T,W>> taskOfferings1 = new ArrayList<>(this.unassignedTasks);
        if (workerGroupings.size() != taskOfferings1.size()) {
            this.viability = AllocationViability.UNKNOWN_ERROR;
            return null;
        }
        CostMatrixWorkerGroupings<T, W> tCostMatrixWorkerGroupings = new CostMatrixWorkerGroupingTidy<>(workerGroupings, taskOfferings1);
        tCostMatrixWorkerGroupings.computeMarginalTaskCosts();
        return tCostMatrixWorkerGroupings;
    }

    private void mapViableAssignments(TaskRequest<T,W> taskRequest) {
        Map<WorkerGrouping<T,W>, TaskCost> workerGroupingMap = taskRequest.getWorkerGroupingMap();
        Set<WorkerGrouping<T,W>> workerGroupings = viableAssignmentMap.computeIfAbsent(taskRequest, k -> new HashSet<>());
        workerGroupingMap.entrySet()
                .stream()
                .filter(entry -> entry.getValue().getFinalValue() != Double.POSITIVE_INFINITY)
                .forEach(entry -> workerGroupings.add(entry.getKey()));
    }

    private void removeSingleWorkerGroupingTasks() {
        boolean checkForSingleWorkerGroupings = true;
        while (checkForSingleWorkerGroupings) {
            checkForSingleWorkerGroupings = false;
            ArrayList<TaskRequest<T,W>> taskCache = new ArrayList<>(unassignedTasks);
            for (TaskRequest<T,W> task : taskCache) {
                if (task.countAvailableWorkerGroupings() == 1) {
                    assignUniqueWorkerGroupingBid(task);
                    checkForSingleWorkerGroupings = true;
                }
            }
        }
    }

    private void addDoNothingTasks() {
        doNothingTaskCount = unassignedWorkerGroupings.size() - unassignedTasks.size();
        List<DoNothingTask<T,W>> extraTasks = new ArrayList<>();

        for (int i = 0; i < doNothingTaskCount; i++) {
            extraTasks.add(new DoNothingTask<>(taskSize));
        }
        extraTasks.forEach(t -> t.tenderGroupingCosts(unassignedWorkerGroupings));
        unassignedTasks.addAll(extraTasks);

    }

    private void assignUniqueWorkerGroupingBid(TaskRequest<T,W> task) {
        Map<WorkerGrouping<T,W>, TaskCost> workerMap = task.getWorkerGroupingMap();
        WorkerGrouping<T,W> singleWorkerGrouping = workerMap.keySet().stream().findFirst().orElseThrow();
        Assignment<T, W> tAssignment = new Assignment<>(task, singleWorkerGrouping);
        assignTask(tAssignment);
        uniqueViableAssignments.put(task, singleWorkerGrouping);
    }

    private void assignTask(Assignment<T, W> tAssignment) {
        confirmedAssignmentSet.add(tAssignment);
        unassignedTasks.remove(tAssignment.task());
        unassignedWorkerGroupings.remove(tAssignment.workerGrouping());

        for (TaskRequest<T,W> taskRequest : unassignedTasks) {
            taskRequest.removeWorkerGroupingOffer(tAssignment.workerGrouping());
        }
    }

    private void resetActiveCostMatrix() {
        confirmedAssignmentSet.clear();

        unassignedWorkerGroupings.clear();
        unassignedWorkerGroupings.addAll(workers);
        unassignedWorkerGroupings.removeAll(uniqueViableAssignments.values());

        unassignedTasks.clear();
        unassignedTasks.addAll(taskRequests);
        unassignedTasks.removeAll(uniqueViableAssignments.keySet());

        addDoNothingTasks();
        this.activeCostMatrix = this.initialCostMatrix.cloneMatrix();
    }

    public boolean applyAlgorithm() {
        boolean outcome = false;

        // Check for whether we have any real tasks in the matrix.
        if (viability == AllocationViability.LIVE) {
        if (solvedMatrices == 0 && failedAssignmentBranches.isEmpty()) {
            outcome = solveCostMatrix();
        } else {
            outcome = iterateSolution();
        }
            // If the matrix has landed with no real tasks.
        } else if (viability == AllocationViability.REAL_TASKS_ALLOCATED) {
            outcome = true;
        }
        if (outcome) {
            if (!uniqueViableAssignments.isEmpty()) {
                uniqueViableAssignments.entrySet().stream()
                        .map(entry -> new Assignment<>(entry.getKey(), entry.getValue()))
                        .forEach(confirmedAssignmentSet::add);
            }
            if (activeCostMatrix!=null)
                confirmAssignments();
        }
//        Just in case there was something amiss with the proposed solution...
        if (confirmedAssignmentSet.isEmpty()) outcome = false;
        else solvedMatrices++;

        return outcome;
    }

    private void confirmAssignments() {

        Set<Assignment<T, W>> assignments = activeCostMatrix.getAssignments();
        for (Assignment<T, W> assignment : assignments) {
            TaskRequest<T,W> task = assignment.task();
            WorkerGrouping<T,W> workerGrouping = assignment.workerGrouping();
            if (confirmedAssignmentSet.stream().noneMatch(assignmentAlreadyConfirmed -> assignmentAlreadyConfirmed.task().equals(task) || assignmentAlreadyConfirmed.workerGrouping().equals(workerGrouping))) {
                confirmedAssignmentSet.add(assignment);
            } else {
                confirmedAssignmentSet.clear();
                break;
            }
        }
    }

    private boolean iterateSolution() {
        boolean outcome = false;

        if (viability == AllocationViability.REAL_TASKS_ALLOCATED){
            return outcome;
        }

        // What is the condition I'm looking for??
        // 1. The last matrix provided a viable solution. ALWAYS TRUE HERE.
        // 2. That solution was later rejected. ALWAYS TRUE HERE.
        // 3. The combinatorial has additional values to generate.
        if (this.activeCombinatorial != null && activeCombinatorial.hasNext()) {
            // What do we do?? add the combination to the failed branches.
            Set<Assignment<T, W>> failedAssignmentBranch = this.activeCostMatrix.getAssignments();
            failedAssignmentBranches.add(failedAssignmentBranch);
        }

        boolean iterativeLoop = true;

        while (iterativeLoop) {

            // WASTING MEMORY!
//            this.invalidMatrices.add(this.activeCostMatrix);


            // There might be a mathematically rigorous way to optimise this search, but for now:
            // voiding the lowest column/row sum assignment only. Could be a shortcut to 2nd most optimal.

            // 5. Store any sets generated this way in a master set of sets generated by this Allocator.
            // 6. Each time a new set is generated, check if we already tried it, and if so move to the next combinatorial to try.
            // 7. If we have tried all the combinatorials from this unviable assignment set and are still asked for more, check whether there exist undiscovered sets, via factorial of the matrix size.
            // 8. If there are undiscovered assignment sets, create a second tier search. This disallows every member of the previously catalogued sets, and iterates through the combinatorial for the second tier set.

            boolean getNextUnviableAssignmentCombination = true;

            // 3. Fetch a combinatorial from the generator, which has to pass several tests. TODO make this search parallel.
            while (getNextUnviableAssignmentCombination) {
                // 1. Start each time from the baseline matrix.
                // Check the Combinatorial generator can update.
                if (!checkCombinatorialState()) {
                    this.viability = AllocationViability.COMBINATORIAL_SEARCH_EXHAUSTED;
                    return false;
                }
                resetActiveCostMatrix();
                // 2. Add the assignments that have been exhausted.
//                Set<Assignment<T,W>> nextAssignmentsToOverride = new HashSet<>(exhaustedAssignments); Trying without the exhausted assignments.
                Set<Assignment<T,W>> nextCombination = this.activeCombinatorial.getNext();
                if (nextCombination == null) {
//                    iterateSearch = false;
                    return false;
                } else if (nextCombination.isEmpty()) {
                    continue;
                }
                Set<Assignment<T,W>> nextAssignmentsToOverride = new HashSet<>(nextCombination);
                nextAssignmentsToOverride.forEach(assignment -> activeCostMatrix.overrideAssignmentCost(assignment, Double.POSITIVE_INFINITY));
                activeCostMatrix.computeMarginalTaskCosts();
                // It also has to still be a viable matrix.
                if (activeCostMatrix.checkRowsAndColumnsAreViable()) {
                    // Then we can solve this matrix.
                    getNextUnviableAssignmentCombination = false;
                } else {
                    // In theory, since the current override combination on its own made the matrix invalid, we can add it to the avoid list.
                    this.activeCombinatorial.addAvoidSet(nextCombination);
                }

            }


            outcome = solveCostMatrix();
            if (outcome) {
                iterativeLoop = false;
//                iterateSearch = false; // I don't think we need to do this as the iteration was already switched off in solveCostMatrix()
            }
        }

        return outcome;
    }

    private boolean checkCombinatorialState() {
        if (this.activeCombinatorial == null || !activeCombinatorial.hasNext()) {
            return createCombinatorial();
        } else if (activeCombinatorial.hasNext()) {
            return true;
        } else throw new IllegalStateException("What else could have happened? Combinatorial error.");
    }

    /** Returns false if it was unable to create a new combinatorial - this means we have exhausted this search space.
     * */
    private boolean createCombinatorial() {
        // ASSUMPTION: we have solved at least one matrix, and this is still the "active matrix".
        if (activeCostMatrix==null) {
            return false;
        }

        // Only true if we're here after exhausting the active combinatorial.
        if (activeCombinatorial != null) {
            assert !activeCombinatorial.hasNext();

            Set<Assignment<T,W>> elementSet = activeCombinatorial.getElementSet();

            // We weren't able to make a viable branch using any of these,
            // so eliminate them permanently as they are otherwise the global optimum;
            elementSet.forEach(assignment -> initialCostMatrix.overrideAssignmentCost(assignment, Double.POSITIVE_INFINITY));

            // Remove them from here as we don't need to check them anymore.
            failedAssignmentBranches.remove(elementSet);
            List<Set<Assignment<T,W>>> branchSets = new ArrayList<>(failedAssignmentBranches);
            for (Set<Assignment<T,W>> failedAssignmentBranch : branchSets) {
                failedAssignmentBranches.remove(failedAssignmentBranch);
                Set<Assignment<T,W>> livePartsOfFailedBranch = new HashSet<>(failedAssignmentBranch);
                livePartsOfFailedBranch.removeAll(elementSet);
                if (!livePartsOfFailedBranch.isEmpty()) failedAssignmentBranches.add(livePartsOfFailedBranch);
            }


            // Check we haven't now made the base matrix unviable. Doing so means we need to backtrack further.
            if (!initialCostMatrix.checkRowsAndColumnsAreViable()) return false;
        }

        // Get the assignments, then set the matrix to null as we know it didn't lead to a viable branch.
        Set<Assignment<T,W>> mostRecentlySucceededAssignments = activeCostMatrix.getAssignments();
        if (mostRecentlySucceededAssignments.isEmpty()) return false;
        activeCostMatrix = null;
        this.failedAssignmentBranches.add(mostRecentlySucceededAssignments);

        Comparator<TaskRequest<T,W>> viableAssignmentCountComparator = (task1, task2) -> {
            int count1 = viableAssignmentMap.get(task1).size();
            int count2 = viableAssignmentMap.get(task2).size();
            if (count1!=count2) return count1 - count2;
            else return task1.hashCode() - task2.hashCode();
        };

        Map<TaskRequest<T,W>, List<Assignment<T,W>>> viableAssignmentListMap = new TreeMap<>(viableAssignmentCountComparator);
        List<Assignment<T,W>> assignmentListVoidOrder = new ArrayList<>();
        viableAssignmentMap.forEach((task, set) -> {
            Set<Assignment<T,W>> assignmentSet = this.convertToHypotheticalAssignments(task, set);
            TreeSet<Assignment<T,W>> assignmentTreeSet = putAssignmentsInRowColumnSumOrder(assignmentSet);
            viableAssignmentListMap.put(task, new LinkedList<>(assignmentTreeSet));
        });


        int numberOfTasks = viableAssignmentListMap.keySet().size();
        Set<TaskRequest<T,W>> tasksWithNoMoreAssignments = new HashSet<>();
        while (tasksWithNoMoreAssignments.size() < numberOfTasks) {
            for (Map.Entry<TaskRequest<T,W>, List<Assignment<T,W>>> entry : viableAssignmentListMap.entrySet()) {
                TaskRequest<T,W> task = entry.getKey();
                List<Assignment<T,W>> assignmentList = entry.getValue();
                if (!assignmentList.isEmpty()) {
                    Assignment<T,W> nextAssignment = assignmentList.remove(0);
                    assignmentListVoidOrder.add(nextAssignment);
                } else {
                    tasksWithNoMoreAssignments.add(task);
                }
            }
        }

        if (assignmentListVoidOrder.isEmpty()) return false;

        Comparator<Assignment<T,W>> marginalCostLevel = getMarginalCostLevelComparator(initialCostMatrix);
        Comparator<Assignment<T,W>> indexComparator = Comparator.comparingInt(assignmentListVoidOrder::indexOf);


        TreeSet<Assignment<T,W>> assignmentTreeSet = new TreeSet<>(
                marginalCostLevel.thenComparing(indexComparator)
        );

        // Add each assignment from the most recently successful assignment set, using the comparator below to determine the order.
        assignmentTreeSet.addAll(mostRecentlySucceededAssignments);

        this.activeCombinatorial = new BinSearchCombAdvanced<>(assignmentTreeSet);


        return true;
    }

    private Comparator<Assignment<T,W>> getMarginalCostLevelComparator(CostMatrixWorkerGroupings<T,W> initialCostMatrix) {
        Comparator<Assignment<T,W>> marginalCostComparator = (assignment1, assignment2) -> {
            double assignmentCost1 = initialCostMatrix.getAssignmentCost(assignment1);
            double assignmentCost2 = initialCostMatrix.getAssignmentCost(assignment2);
            if (assignmentCost1 < 0)
                assignmentCost1 = assignment1.task().getCost(assignment1.workerGrouping());
            if (assignmentCost2 < 0)
                assignmentCost2 = assignment1.task().getCost(assignment2.workerGrouping());
            return Double.compare(assignmentCost1, assignmentCost2);
        };
        return marginalCostComparator;
    }

    @NotNull
    private static <T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> Comparator<Assignment<T,W>> getRiskLevelComparator(Map<Assignment<T,W>, Integer> highRiskAssignmentMap) {
        Comparator<Assignment<T,W>> assignmentRiskLevel = (assignment1, assignment2) -> {
            Integer risk1 = highRiskAssignmentMap.get(assignment1);
            Integer risk2 = highRiskAssignmentMap.get(assignment2);
            if (risk1 == null) {
                risk1 = 0;
            }
            if (risk2 == null) {
                risk2 = 0;
            }
            return risk2 - risk1;
        };
        return assignmentRiskLevel;
    }

    private Set<Assignment<T,W>> convertToHypotheticalAssignments(TaskRequest<T,W> task, Set<WorkerGrouping<T,W>> set) {
        return set.stream().map(tWorkerGrouping -> new Assignment<>(task, tWorkerGrouping)).collect(Collectors.toSet());
    }

    private TreeSet<Assignment<T,W>> putAssignmentsInRowColumnSumOrder(Set<Assignment<T,W>> unviableAssignmentSet) {
        Comparator<Assignment<T,W>> assignmentComparator = getAssignmentComparator();

        TreeSet<Assignment<T,W>> assignmentTreeSet = new TreeSet<>(assignmentComparator);

        Set<Assignment<T,W>> actualTaskAssignments = unviableAssignmentSet.stream().filter(this::doNothingTaskFilter).collect(Collectors.toSet());

        assignmentTreeSet.addAll(actualTaskAssignments);

        return assignmentTreeSet;
    }

    @NotNull
    private Comparator<Assignment<T,W>> getAssignmentComparator() {
        return (assignment1, assignment2) -> {
            double crossedSum1 = sumRowAndColumnForAssignment(assignment1);
            double crossedSum2 = sumRowAndColumnForAssignment(assignment2);
            if (crossedSum1 == crossedSum2) return assignment1.hashCode() - assignment2.hashCode();
            else return Double.compare(crossedSum1, crossedSum2);
        };
    }

    private Assignment<T,W> findLowestRowColumnSum(CostMatrixWorkerGroupings<T,W> costMatrix) {
        Set<Assignment<T,W>> costMatrixAssignments = costMatrix.getAssignments();
        double bestSum = Double.MAX_VALUE;
        Assignment<T,W> lowestSummedAssignment = null;
        for (Assignment<T,W> currentAssignment : costMatrixAssignments) {
            double currentSum = sumRowAndColumnForAssignment(currentAssignment);
            if (currentSum < bestSum) lowestSummedAssignment = currentAssignment;
        }
        return lowestSummedAssignment;
    }

    public double sumRowAndColumnForAssignment(Assignment<T,W> assignment) {
        double sum = 0D;
        TaskRequest<T,W> task = assignment.task();
        WorkerGrouping<T,W> tWorkerGrouping = assignment.workerGrouping();
        for (WorkerGrouping<T,W> worker : this.workers) {
            double cost = task.getCost(worker);
            if (cost < Double.POSITIVE_INFINITY)
                sum += cost;
        }
        for (TaskRequest<T,W> taskRequest : this.taskRequests) {
            if (taskRequest == task) continue;
            double cost = taskRequest.getCost(tWorkerGrouping);
            if (cost < Double.POSITIVE_INFINITY)
                sum += cost;
        }
        return sum;
    }

    private boolean checkForUnviableAssignments() {
        Set<Assignment<T,W>> assignments = new HashSet<>(activeCostMatrix.getAssignments());


        return failedAssignmentBranches.contains(assignments);

    }

    public Set<Assignment<T,W>> getAssignedTasks() {
        return confirmedAssignmentSet.stream().filter(assignment -> !assignment.task().getClass().equals(DoNothingTask.class)).collect(Collectors.toUnmodifiableSet());
    }

    protected void addUnviableAssignmentSet(Set<Assignment<T,W>> unviableSet) {
        if (unviableSet.isEmpty())
            return;
        failedAssignmentBranches.add(unviableSet);
    }

    private boolean solveCostMatrix() {


        if (activeCostMatrix == null) {
            if (this.viability == AllocationViability.REAL_TASKS_ALLOCATED)
                return true;
            else
                throw new IllegalStateException("No Cost Matrix to solve!" + this);
        }

        boolean checkForSolution = true;
        while (checkForSolution) {
            boolean tryIterating = false;
//        1. Find minimum crossings needed to cross all zeros and compare with size.
//            Do we already have a solved matrix?
            checkForSolution = activeCostMatrix.applyMinimumCrossings();

//            If we seem to have a solved matrix...
            if (checkForSolution) {
                // 4. Check all the assignments are valid as a set. TODO There may be a back door here where it can flip between these states...
                boolean foundUnviableAssignments = checkForUnviableAssignments();

                if (foundUnviableAssignments) {
                    // If there are some, we will need to break this loop and try the iteration of matrix generation.
                    tryIterating = true;
                    checkForSolution = false;
                } else {
                    // When none of the viability conditions are breached, return true, so we can confirm these assignments.
                    return true;
                }
            }

//        2. Assuming solution not reached, attempt to modify the matrix. If no modification was made, no progress can be made with this matrix.
            if (!tryIterating) {
                checkForSolution = activeCostMatrix.modifyCostsByLowestUncrossedValue();
            }
        }

        return false;
    }

    public double getSumOfAssignmentCosts() {
        return activeCostMatrix.getSumOfAssignments();
    }

    public AllocationViability getViability() {
        return viability;
    }

    private boolean doNothingTaskFilter(Assignment<T,W> assignment) {
        boolean doNothing = assignment.task().getClass().equals(DoNothingTask.class);
        if (doNothing) {
            System.out.println("Removing do nothing!");
        }
        return !doNothing;
    }

    public enum AllocationViability {
        BASE_COSTS_CONTAINED_INFINITY_COLUMN,
        COMBINATORIAL_SEARCH_EXHAUSTED,
        BOTH_RECURSIVE_SEARCHES_TRIGGERED,
        REAL_TASKS_ALLOCATED,
        UNKNOWN_ERROR, LIVE
    }

    private Comparator<Set<Assignment<T,W>>> getAssignmentSetComparator() {
        return (set1, set2) -> {
            int sizeComparison = set1.size() - set2.size();
            return sizeComparison != 0 ? sizeComparison : set1.hashCode() - set2.hashCode();
        };
    }


}
