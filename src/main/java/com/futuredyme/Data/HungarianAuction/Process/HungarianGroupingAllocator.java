package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Utils.ExhuastiveIterativeCombinatorial;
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
public class HungarianGroupingAllocator<T> {
    private final CostMatrixWorkerGroupings<T> initialCostMatrix;
    private final List<WorkerGrouping<T>> workers;
    private final List<TaskRequest<T>> taskRequests;
    private final int taskSize;
    private final Set<WorkerGrouping<T>> unassignedWorkerGroupings = new HashSet<>();
    private final Map<TaskRequest<T>, Set<WorkerGrouping<T>>> viableAssignmentMap = new HashMap<>();
    private final Set<TaskRequest<T>> unassignedTasks = new HashSet<>();
    private final Map<TaskRequest<T>, WorkerGrouping<T>> uniqueViableAssignments = new HashMap<>();
    private final Set<Assignment<T>> confirmedAssignmentSet = new HashSet<>();
    private final Set<Set<Assignment<T>>> unviableAssignmentCombinations = new HashSet<>();
    private final Set<CostMatrixWorkerGroupings<T>> invalidMatrices = new TreeSet<>(Comparator.comparing(CostMatrixWorkerGroupings::getId));
    int failedMatrices = 0;
    private CostMatrixWorkerGroupings<T> bestCostMatrix = null;
    private CostMatrixWorkerGroupings<T> activeCostMatrix = null;
    private ExhuastiveIterativeCombinatorial<Assignment<T>> activeCombinatorial = null;
    private boolean useUnviableAssignmentModification = false;
    private boolean iterateSearch = false;
    private AllocationViability viability;

    private int doNothingTaskCount;


    public HungarianGroupingAllocator(List<WorkerGrouping<T>> workers, List<TaskRequest<T>> taskRequests, int taskSize) {
        this.workers = Collections.unmodifiableList(workers);
        this.taskRequests = Collections.unmodifiableList(taskRequests);
        this.taskSize = taskSize;
        unassignedWorkerGroupings.addAll(workers);
        unassignedTasks.addAll(taskRequests);

//        * 1. Iterate through each task, asking the list of workerGrouping for their price. DONE
        computeBaseCosts();
        this.initialCostMatrix = computeCostMatrix();

        if (this.viability == AllocationViability.LIVE) {

            this.activeCostMatrix = initialCostMatrix.cloneMatrix();
            this.bestCostMatrix = activeCostMatrix;

        }
    }

    private void computeBaseCosts() {
        for (TaskRequest<T> taskRequest : unassignedTasks) {
            taskRequest.tenderGroupingCosts(unassignedWorkerGroupings);
            this.mapViableAssignments(taskRequest);
        }

        if (viableAssignmentMap.values().stream().anyMatch(Set::isEmpty)) {
            this.viability = AllocationViability.BASE_COSTS_CONTAINED_INFINITY_COLUMN;
        } else {
            this.viability = AllocationViability.LIVE;
        }
//        for (TaskRequest<T> taskRequest : unassignedTasks) {
//            if (taskRequest.noFiniteCostOffered()) {
//                taskRequest.tenderGroupingCosts(unassignedWorkerGroupings);
//                this.viability = AllocationViability.BASE_COSTS_CONTAINED_INFINITY_COLUMN;
//                return;
//            }
//        }
    }

    private CostMatrixWorkerGroupings<T> computeCostMatrix() {
        //        * 6. If there are more workerGroupings than tasks, add additional tasks which will have a cost of zero. DONE.
//        TODO needs to safely return a failure if there are more tasks than available workers.
        removeSingleWorkerGroupingTasks();
        if (unassignedTasks.isEmpty()) {
            this.viability = AllocationViability.REAL_TASKS_ALLOCATED;
        }
        addDoNothingTasks();
        List<WorkerGrouping<T>> workerGroupings = new ArrayList<>(this.unassignedWorkerGroupings);
        List<TaskRequest<T>> taskOfferings1 = new ArrayList<>(this.unassignedTasks);
        CostMatrixWorkerGroupings<T> tCostMatrixWorkerGroupings = new CostMatrixWorkerGroupings<>(workerGroupings, taskOfferings1);
        tCostMatrixWorkerGroupings.computeMarginalTaskCosts();
        return tCostMatrixWorkerGroupings;
    }

    private void mapViableAssignments(TaskRequest<T> taskRequest) {
        Map<WorkerGrouping<T>, TaskCost> workerGroupingMap = taskRequest.getWorkerGroupingMap();
        Set<WorkerGrouping<T>> workerGroupings = viableAssignmentMap.computeIfAbsent(taskRequest, k -> new HashSet<>());
        workerGroupingMap.entrySet()
                .stream()
                .filter(entry -> entry.getValue().getFinalValue() != Double.POSITIVE_INFINITY)
                .forEach(entry -> workerGroupings.add(entry.getKey()));
    }

    private void removeSingleWorkerGroupingTasks() {
        boolean checkForSingleWorkerGroupings = true;
        while (checkForSingleWorkerGroupings) {
            checkForSingleWorkerGroupings = false;
            ArrayList<TaskRequest<T>> taskCache = new ArrayList<>(unassignedTasks);
            for (TaskRequest<T> task : taskCache) {
                if (task.countAvailableWorkerGroupings() == 1) {
                    assignUniqueWorkerGroupingBid(task);
                    checkForSingleWorkerGroupings = true;
                }
            }
        }
    }

    private void addDoNothingTasks() {
        doNothingTaskCount = unassignedWorkerGroupings.size() - unassignedTasks.size();
        List<DoNothingTask<T>> extraTasks = new ArrayList<>();

        for (int i = 0; i < doNothingTaskCount; i++) {
            extraTasks.add(new DoNothingTask<>(taskSize));
        }
        extraTasks.forEach(t -> t.tenderGroupingCosts(unassignedWorkerGroupings));
        unassignedTasks.addAll(extraTasks);

    }

    private void assignUniqueWorkerGroupingBid(TaskRequest<T> task) {
        Map<WorkerGrouping<T>, TaskCost> workerMap = task.getWorkerGroupingMap();
        WorkerGrouping<T> singleWorkerGrouping = workerMap.keySet().stream().findFirst().orElseThrow();
        Assignment<T> tAssignment = new Assignment<>(task, singleWorkerGrouping);
        assignTask(tAssignment);
        uniqueViableAssignments.put(task, singleWorkerGrouping);
    }

    private void assignTask(Assignment<T> tAssignment) {
        confirmedAssignmentSet.add(tAssignment);
        unassignedTasks.remove(tAssignment.task());
        unassignedWorkerGroupings.remove(tAssignment.workerGrouping());

        for (TaskRequest<T> taskRequest : unassignedTasks) {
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

        boolean outcome = solveCostMatrix();

        if (outcome) confirmAssignments();
        if (confirmedAssignmentSet.isEmpty()) outcome = false;
//        * 9. Get assignments from the relative cost matrix, add them to the assignedTasks map.
        while (iterateSearch) {
            outcome = iterateSolution();
            if (outcome) {
                if (!uniqueViableAssignments.isEmpty()) {
                    uniqueViableAssignments.entrySet().stream()
                            .map(entry -> new Assignment<>(entry.getKey(), entry.getValue()))
                            .forEach(confirmedAssignmentSet::add);
                }
                confirmAssignments();
            }
        }
        return outcome;
    }

    private void confirmAssignments() {

        Set<Assignment<T>> assignments = bestCostMatrix.getAssignments();
        for (Assignment<T> assignment : assignments) {
            TaskRequest<T> task = assignment.task();
            WorkerGrouping<T> workerGrouping = assignment.workerGrouping();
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

        boolean iterativeLoop = true;

        while (iterativeLoop) {

                // WASTING MEMORY!
//            this.invalidMatrices.add(this.activeCostMatrix);
            failedMatrices++;

            // There might be a mathematically rigorous way to optimise this search, but for now:
            // voiding the lowest column/row sum assignment only. Could be a shortcut to 2nd most optimal.

            // 5. Store any sets generated this way in a master set of sets generated by this Allocator.
            // 6. Each time a new set is generated, check if we already tried it, and if so move to the next combinatorial to try.
            // 7. If we have tried all the combinatorials from this unviable assignment set and are still asked for more, check whether there exist undiscovered sets, via factorial of the matrix size.
            // 8. If there are undiscovered assignment sets, create a second tier search. This disallows every member of the previously catalogued sets, and iterates through the combinatorial for the second tier set.

            boolean getNextUnviableAssignmentCombination = true;
            // 3. Fetch a combinatorial from the generator, which has to pass several tests.
            while (getNextUnviableAssignmentCombination) {
                // 1. Start each time from the baseline matrix.
                // Check the Combinatorial generator can update.
                if (!checkCombinatorialState()) {
                    this.viability = AllocationViability.COMBINATORIAL_SEARCH_EXHAUSTED;
                    iterateSearch = false;
                    return false;
                }
                resetActiveCostMatrix();
                // 2. Add the assignments that have been exhausted.
//                Set<Assignment<T>> nextAssignmentsToOverride = new HashSet<>(exhaustedAssignments); Trying without the exhausted assignments.
                Set<Assignment<T>> nextCombination = this.activeCombinatorial.getNextCombination();
                if (nextCombination == null) {
                    iterateSearch = false;
                    return false;
                }
                Set<Assignment<T>> nextAssignmentsToOverride = new HashSet<>(nextCombination);
                    nextAssignmentsToOverride.removeIf(confirmedAssignmentSet::contains); // TODO Separate the singletons so this line isn't needed.
                    if (nextAssignmentsToOverride.isEmpty()) continue;
                    nextAssignmentsToOverride.forEach(assignment -> activeCostMatrix.overrideAssignmentCost(assignment, Double.POSITIVE_INFINITY));
                    activeCostMatrix.computeMarginalTaskCosts();
                    // It also has to still be a viable matrix.
                    if (activeCostMatrix.checkRowsAndColumnsAreViable()) {
                        // Then we can solve this matrix.
                        getNextUnviableAssignmentCombination = false;
                    }
//                } COMMMENT 2112
            }


            outcome = solveCostMatrix();
            if (outcome) {
                iterativeLoop = false;
                iterateSearch = false;
            }

        }

        return outcome;
    }

    private boolean checkCombinatorialState() {
        if (this.activeCombinatorial == null) {
            return createCombinatorial();
        } else if (activeCombinatorial.hasNextCombination()) {
            return true;
        } else if (!activeCombinatorial.hasNextCombination()) {
            this.viability = AllocationViability.COMBINATORIAL_SEARCH_EXHAUSTED;
            return false;
        } else throw new IllegalStateException("What else could have happened? Combinatorial error.");
    }

    private boolean createCombinatorial() {
        // NEW CODE

        Map<TaskRequest<T>, List<Assignment<T>>> viableAssignmentListMap = new HashMap<>();
        List<Assignment<T>> assignmentListVoidOrder = new ArrayList<>();
        viableAssignmentMap.forEach((task, set) -> {
            Set<Assignment<T>> assignmentSet = this.convertToHypotheticalAssignments(task, set);
            TreeSet<Assignment<T>> assignmentTreeSet = putAssignmentsInRowColumnSumOrder(assignmentSet);
            viableAssignmentListMap.put(task, new LinkedList<>(assignmentTreeSet));
        });


        // For each linked list, if the size is greater than 1, take the first item.
        // When all sets have only a single item remaining, that is the maximum number of viable combinations to void.
        int numberOfTasks = viableAssignmentListMap.keySet().size();
        Set<TaskRequest<T>> tasksWithOnlyOneRemainingAssignment = new HashSet<>();
        while (tasksWithOnlyOneRemainingAssignment.size() < numberOfTasks) {
            for (Map.Entry<TaskRequest<T>, List<Assignment<T>>> entry : viableAssignmentListMap.entrySet()) {
                TaskRequest<T> task = entry.getKey();
                List<Assignment<T>> assignmentList = entry.getValue();
                if (assignmentList.size() > 1) {
                    Assignment<T> nextAssignment = assignmentList.remove(0);
                    assignmentListVoidOrder.add(nextAssignment);
                } else {
                    tasksWithOnlyOneRemainingAssignment.add(task);
                }
            }
        }

        if (assignmentListVoidOrder.isEmpty()) return false;

        Map<Assignment<T>, Integer> highRiskAssignmentMap = new HashMap<>();

        unviableAssignmentCombinations.forEach(set -> set.forEach(assignment ->
                        highRiskAssignmentMap.compute(assignment, (key, value) -> (value == null) ? 1 : value + 1)
                )
        );

        Comparator<Assignment<T>> indexComparator = Comparator.comparingInt(assignmentListVoidOrder::indexOf);

        Comparator<Assignment<T>> assignmentRiskLevel = getRiskLevelComparator(highRiskAssignmentMap);

        Comparator<Assignment<T>> marginalCostLevel = getMarginalCostLevelComparator(initialCostMatrix);

        TreeSet<Assignment<T>> assignmentTreeSetInVoidOrder = new TreeSet<>(
                marginalCostLevel
                        .thenComparing(assignmentRiskLevel)
                        .thenComparing(indexComparator)
        );

        assignmentTreeSetInVoidOrder.addAll(assignmentListVoidOrder);

        this.activeCombinatorial = new ExhuastiveIterativeCombinatorial<>(assignmentTreeSetInVoidOrder);

        return true;
    }

    private Comparator<Assignment<T>> getMarginalCostLevelComparator(CostMatrixWorkerGroupings<T> initialCostMatrix) {
        Comparator<Assignment<T>> marginalCostComparator = (assignment1, assignment2) -> {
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
    private static <T> Comparator<Assignment<T>> getRiskLevelComparator(Map<Assignment<T>, Integer> highRiskAssignmentMap) {
        Comparator<Assignment<T>> assignmentRiskLevel = (assignment1, assignment2) -> {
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

    private Set<Assignment<T>> convertToHypotheticalAssignments(TaskRequest<T> task, Set<WorkerGrouping<T>> set) {
        return set.stream().map(tWorkerGrouping -> new Assignment<>(task, tWorkerGrouping)).collect(Collectors.toSet());
    }

    private TreeSet<Assignment<T>> putAssignmentsInRowColumnSumOrder(Set<Assignment<T>> unviableAssignmentSet) {
        Comparator<Assignment<T>> assignmentComparator = getAssignmentComparator();

        TreeSet<Assignment<T>> assignmentTreeSet = new TreeSet<>(assignmentComparator);

        Set<Assignment<T>> actualTaskAssignments = unviableAssignmentSet.stream().filter(this::doNothingTaskFilter).collect(Collectors.toSet());

        assignmentTreeSet.addAll(actualTaskAssignments);

        return assignmentTreeSet;
    }

    @NotNull
    private Comparator<Assignment<T>> getAssignmentComparator() {
        return (assignment1, assignment2) -> {
            double crossedSum1 = sumRowAndColumnForAssignment(assignment1);
            double crossedSum2 = sumRowAndColumnForAssignment(assignment2);
            if (crossedSum1 == crossedSum2) return assignment1.hashCode() - assignment2.hashCode();
            else return Double.compare(crossedSum1, crossedSum2);
        };
    }

    private Assignment<T> findLowestRowColumnSum(CostMatrixWorkerGroupings<T> costMatrix) {
        Set<Assignment<T>> costMatrixAssignments = costMatrix.getAssignments();
        double bestSum = Double.MAX_VALUE;
        Assignment<T> lowestSummedAssignment = null;
        for (Assignment<T> currentAssignment : costMatrixAssignments) {
            double currentSum = sumRowAndColumnForAssignment(currentAssignment);
            if (currentSum < bestSum) lowestSummedAssignment = currentAssignment;
        }
        return lowestSummedAssignment;
    }

    public double sumRowAndColumnForAssignment(Assignment<T> assignment) {
        double sum = 0D;
        TaskRequest<T> task = assignment.task();
        WorkerGrouping<T> tWorkerGrouping = assignment.workerGrouping();
        for (WorkerGrouping<T> worker : this.workers) {
            double cost = task.getCost(worker);
            if (cost < Double.POSITIVE_INFINITY)
                sum += cost;
        }
        for (TaskRequest<T> taskRequest : this.taskRequests) {
            if (taskRequest == task) continue;
            double cost = taskRequest.getCost(tWorkerGrouping);
            if (cost < Double.POSITIVE_INFINITY)
                sum += cost;
        }
        return sum;
    }

    private void checkForUnviableAssignments() {
        Set<Assignment<T>> assignments = new HashSet<>(activeCostMatrix.getAssignments());
        assignments.addAll(confirmedAssignmentSet);

        List<Set<Assignment<T>>> list = unviableAssignmentCombinations.stream().filter(assignments::containsAll).toList();

        if (!list.isEmpty()) {
            useUnviableAssignmentModification = true;
            bestCostMatrix = null;
        } else useUnviableAssignmentModification = false;
    }

    public Set<Assignment<T>> getAssignedTasks() {
        return confirmedAssignmentSet.stream().filter(assignment -> !assignment.task().getClass().equals(DoNothingTask.class)).collect(Collectors.toUnmodifiableSet());
    }

    public void addUnviableAssignmentSet(Set<Assignment<T>> unviableSet) {
        if (unviableSet.isEmpty())
            return;
        unviableAssignmentCombinations.add(unviableSet);
    }

    private boolean solveCostMatrix() {


        if (activeCostMatrix == null) {
            resetActiveCostMatrix();
        }

        boolean checkForSolution = true;
        while (checkForSolution) {
            boolean beginIterating = false;
//        1. Find minimum crossings needed to cross all zeros and compare with size.
//            Do we already have a solved matrix?
            checkForSolution = activeCostMatrix.applyMinimumCrossings();

//            If we seem to have a solved matrix...
            if (checkForSolution) {
                // 4. Check all the assignments are valid as a set. TODO There may be a back door here where it can flip between these states...
                checkForUnviableAssignments();

                if (useUnviableAssignmentModification) {
                    // If there are some, we will need to break this loop and try the iteration of matrix generation.
                    iterateSearch = true;
                    beginIterating = true;
                    checkForSolution = false;
                } else {
                    // When none of the viability conditions are breached, return true, so we can confirm these assignments.
                    double sumOfAssignmentsActive = activeCostMatrix.getSumOfAssignments();
                    double sumOfAssignmentsBest = bestCostMatrix == null ? Double.POSITIVE_INFINITY : bestCostMatrix.getSumOfAssignments();
                    if (sumOfAssignmentsActive < sumOfAssignmentsBest) bestCostMatrix = activeCostMatrix;
                    iterateSearch = false;
                    return true;
                }
            }

//        2. Assuming solution not reached, attempt to modify the matrix. If no modification was made, no progress can be made with this matrix.
            if (!beginIterating) {
                checkForSolution = activeCostMatrix.modifyCostsByLowestUncrossedValue();
            }
        }

        return false;
    }

    public double getSumOfAssignmentCosts() {
        return bestCostMatrix.getSumOfAssignments();
    }

    public AllocationViability getViability() {
        return viability;
    }

    private boolean doNothingTaskFilter(Assignment<T> assignment) {
        boolean doNothing = assignment.task().getClass().equals(DoNothingTask.class);
        if (doNothing) {
            System.out.println("Removing do nothing!");
        }
        return !doNothing;
    }

    public enum AllocationViability {
        BASE_COSTS_CONTAINED_INFINITY_COLUMN, COMBINATORIAL_SEARCH_EXHAUSTED, BOTH_RECURSIVE_SEARCHES_TRIGGERED, REAL_TASKS_ALLOCATED, LIVE
    }

}
