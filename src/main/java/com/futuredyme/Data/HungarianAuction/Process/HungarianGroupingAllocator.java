package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Utils.CartesianProduct;
import com.futuredyme.Utils.ExhuastiveIterativeCombinatorial;
import com.futuredyme.Utils.MathsUtils;
import com.futuredyme.Utils.RecursiveCombinatorialGenerator;

import java.util.*;
import java.util.stream.Collectors;

/**<ul>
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
 *
 *
 */
public class HungarianGroupingAllocator<T> {
    private CostMatrixWorkerGroupings<T> bestCostMatrix;
    private CostMatrixWorkerGroupings<T> activeCostMatrix;

    private final List<WorkerGrouping<T>> workers;
    private final List<TaskOffering<T>> taskOfferings;
    private final int taskSize;
    private long maxTheoreticalAssignments = -1;

    private final Set<WorkerGrouping<T>> unassignedWorkerGroupings = new HashSet<>();
    private final Set<TaskOffering<T>> unassignedTasks = new HashSet<>();

    private final Set<Assignment<T>> confirmedAssignmentSet = new HashSet<>();

    private final Set<Set<Assignment<T>>> unviableAssignmentCombinations = new HashSet<>();
    private ExhuastiveIterativeCombinatorial<Assignment<T>> activeCombinatorial = null;
    private final Set<Assignment<T>> exhaustedAssignments = new HashSet<>();
    private final List<ProtectedWorkers<T>> protectedWorkersList = new ArrayList<>();
    private boolean useUnviableAssignmentModification = false;
    private boolean useProtectedWorkersCombinatorial = false;
    private final List<CostMatrixWorkerGroupings<T>> invalidMatrices = new ArrayList<>();
    private CartesianProduct<Set<WorkerGrouping<T>>> cartProdProtectWorkers;
    private AllocationViability viability;
    private Set<Assignment<T>> currentUnviableSeedSet;


    public HungarianGroupingAllocator(List<WorkerGrouping<T>> workers, List<TaskOffering<T>> taskOfferings, int taskSize) {
        this.workers = Collections.unmodifiableList(workers);
        this.taskOfferings = Collections.unmodifiableList(taskOfferings);
        this.taskSize = taskSize;
        unassignedWorkerGroupings.addAll(workers);
        unassignedTasks.addAll(taskOfferings);

//        * 1. Iterate through each task, asking the list of workerGrouping for their price. DONE
        boolean allocationViability = computeBaseCosts();

        if (allocationViability) {
//        * 2. If any tasks can only be performed by a single worker, assign those, and remove the worker from the pool. DONE
//        * 3. Continue to repeat step 2 until a complete pass is made with no assignments. DONE
            removeSingleWorkerGroupingTasks();

//        * 4. Adding the remaining tasks to a pool. DONE (It's whatever is left in the set.)
//        * 5. Create a pool of workerGroupings. DONE (Same as above.)

//        * 6. If there are more workerGroupings than tasks, add additional tasks which will have a cost of zero. DONE.
            addDoNothingTasks();

//        * 7. Create an active matrix from these two pools.
            this.activeCostMatrix = computeCostMatrix();
            this.activeCostMatrix.computeMarginalTaskCosts();
            this.bestCostMatrix = activeCostMatrix;
            this.viability = AllocationViability.LIVE;
        }
    }

    public boolean applyAlgorithm() {
//        if (unassignedTasks.isEmpty()) return true;

        //        * 8. Apply the algorithm.
        boolean outcome = applyHungarianAlgorithm();

        if (outcome)
            confirmAssignments();
        if (confirmedAssignmentSet.isEmpty())
            outcome = false;
//        * 9. Get assignments from the relative cost matrix, add them to the assignedTasks map.
        return outcome;
    }

    private void confirmAssignments() {
        Set<Assignment<T>> assignments = bestCostMatrix.getAssignments();
        for (Assignment<T> assignment :
                assignments) {
            TaskOffering<T> task = assignment.task();
            WorkerGrouping<T> workerGrouping = assignment.workerGrouping();
            if (confirmedAssignmentSet.stream().noneMatch(
                    assignmentAlreadyConfirmed ->
                            assignmentAlreadyConfirmed.task().equals(task) ||
                                    assignmentAlreadyConfirmed.workerGrouping().equals(workerGrouping))) {
                confirmedAssignmentSet.add(assignment);
            } else {
                confirmedAssignmentSet.clear();
                break;
            }
        }
    }

    private boolean findRecursiveSolution() {
        boolean outcome = false;

        if (useProtectedWorkersCombinatorial && useUnviableAssignmentModification) {
            this.viability = AllocationViability.BOTH_RECURSIVE_SEARCHES_TRIGGERED;
            return outcome;
        }

        if (maxTheoreticalAssignments < 0) {
            maxTheoreticalAssignments = MathsUtils.factorial(this.workers.size());
        }

        if(unviableAssignmentCombinations.size() == maxTheoreticalAssignments ||
                exhaustedAssignments.size() >= (taskOfferings.size()*taskOfferings.size()- workers.size()) ||
        maxTheoreticalAssignments == 0) {
            this.viability = AllocationViability.COMBINATORIAL_SEARCH_EXHAUSTED;
            confirmedAssignmentSet.clear();
            return outcome;
        }

        if (useUnviableAssignmentModification) {

            boolean recursiveLoop = true;

            while (recursiveLoop) {
                confirmedAssignmentSet.clear();
                unassignedWorkerGroupings.clear();
                unassignedWorkerGroupings.addAll(workers);
                unassignedTasks.clear();
                unassignedTasks.addAll(taskOfferings);

            /* Cartesian Combinatorial initializer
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
//            generator = this.cartesianProductGenerator;

             */
                this.invalidMatrices.add(this.activeCostMatrix);

                // Updated Combinatorial generator.
                ExhuastiveIterativeCombinatorial<Assignment<T>> generator;
                boolean combinatorialFromUnviableSet = false;
                if (this.activeCombinatorial == null) {
                    combinatorialFromUnviableSet = createCombinatorialFromUnviableSet();
                } else if (!activeCombinatorial.hasNextCombination()) {
                    Set<Assignment<T>> elementSet = activeCombinatorial.getElementSet();
                    exhaustedAssignments.addAll(elementSet);
                    if (exhaustedAssignments.size()== maxTheoreticalAssignments) recursiveLoop = false;
                    currentUnviableSeedSet = null;
                    combinatorialFromUnviableSet = createCombinatorialFromUnviableSet();
                }

                    if (!combinatorialFromUnviableSet) return false;

                // There might be a mathematically rigorous way to optimise this search, but for now:
                // 4. If we need further assignment sets to try, work through the combinatorial of all subsets from this first unviable set.
                // 5. Store any sets generated this way in a master set of sets generated by this Allocator.
                // 6. Each time a new set is generated, check if we already tried it, and if so move to the next combinatorial to try.
                // 7. If we have tried all the combinatorials from this unviable assignment set and are still asked for more, check whether there exist undiscovered sets, via factorial of the matrix size.
                // 8. If there are undiscovered assignment sets, create a second tier search. This disallows every member of the previously catalogued sets, and iterates through the combinatorial for the second tier set.

                // 1. Start each time from the baseline matrix.
                this.activeCostMatrix = computeCostMatrix();
                // 2. Fetch a combinatorial from the generator.
                Set<Assignment<T>> nextAssignmentsToOverride = new HashSet<>(this.activeCombinatorial.getNextCombination());
                // 3. Add the assignments that have been exhausted.
                nextAssignmentsToOverride.addAll(exhaustedAssignments);
                // 4. Override all these assignments in the matrix.
                nextAssignmentsToOverride.forEach(assignment -> activeCostMatrix.overrideAssignmentCost(assignment, Double.POSITIVE_INFINITY));
                // 5. Compute the marginal costs for this round.
                activeCostMatrix.computeMarginalTaskCosts();
                // 6. Skip ahead to applying the algorithm.

                // Use a cartesian product to check which of the valid assignment options is optimal.
                // TODO: run deeper empirical analysis of voiding the lowest column/row sum assignment only. Could be a shortcut to 2nd most optimal.

            /* Combinatorial Loop
            while (generator.hasNextList()) {
                List<Assignment<T>> nextList = generator.getNextList();
                Set<Assignment<T>> nextAssignmentsAsSet = new HashSet<>(nextList);
                if (overriddenAssignments.contains(nextAssignmentsAsSet)) continue;
                overriddenAssignments.add(nextAssignmentsAsSet);
                nextList.forEach(invalidAssignment ->
                        activeCostMatrix.overrideAssignmentCost(invalidAssignment, Double.POSITIVE_INFINITY)
                );
                          */

                outcome = applyHungarianAlgorithm();
                if (outcome) recursiveLoop = false;
            }

        }

        if(useProtectedWorkersCombinatorial) {
            CartesianProduct<Set<WorkerGrouping<T>>> generator;
            // Initialise the generator if this is the first method call.
            if (this.cartProdProtectWorkers == null) {
                RecursiveCombinatorialGenerator<WorkerGrouping<T>> protectedWorkersRecursiveCombinatorialGenerator = new RecursiveCombinatorialGenerator<>();
                List<List<Set<WorkerGrouping<T>>>> protectionMatrix = new ArrayList<>();
                for (ProtectedWorkers<T> protectedWorkers :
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
                } else return tryWithoutTheseWorkers.containsAll(workerGrouping.getWorkerUnits());
            });
            int workersOmitted = protectedWorkersList.stream().map(ProtectedWorkers::claimants).collect(Collectors.toSet()).size();
            Set<TaskOffering<T>> doNothingTasks = unassignedTasks.stream()
                    .filter(taskOffering -> taskOffering.getClass() == DoNothingTask.class)
                    .limit(workersOmitted)
                    .collect(Collectors.toSet());
            unassignedTasks.removeAll(doNothingTasks);


            this.activeCostMatrix = computeCostMatrix();
            activeCostMatrix.computeMarginalTaskCosts();

            outcome = applyHungarianAlgorithm();

        }

        return outcome;
}

    private long computeMaxAssignmentsPossible() {
        List<Integer> choicesPerTask = new ArrayList<>();
        Set<WorkerGrouping<T>> hypotheticallyAvailableWorkerGroupings = new HashSet<>(workers);
        List<TaskOffering<T>> taskOfferingQueue = new LinkedList<>(taskOfferings);
        while (!taskOfferingQueue.isEmpty()) {
            taskOfferingQueue.sort(Comparator.comparing(taskOffering ->
                    hypotheticallyAvailableWorkerGroupings.stream()
                            .filter(workerGrouping -> taskOffering.getWorkerGroupingMap().containsKey(workerGrouping))
                            .count()
                    )
            );
            TaskOffering<T> nextTaskOffering = taskOfferingQueue.get(0);
            Set<WorkerGrouping<T>> workerGroupings = new HashSet<>(nextTaskOffering.getWorkerGroupingMap().keySet());
            workerGroupings.retainAll(hypotheticallyAvailableWorkerGroupings);
            if (workerGroupings.isEmpty()) return 0L;
            choicesPerTask.add(workerGroupings.size());
            ArrayList<WorkerGrouping<T>> groupingArrayList = new ArrayList<>(workerGroupings);
            groupingArrayList.sort(Comparator.comparing(workerGrouping -> taskOfferingQueue.stream()
                    .filter(taskOffering -> taskOffering.getWorkerGroupingMap().containsKey(workerGrouping))
                    .count()));
            WorkerGrouping<T> tWorkerGrouping = groupingArrayList.get(0);
            hypotheticallyAvailableWorkerGroupings.remove(tWorkerGrouping);
        }
        return choicesPerTask.stream().map(integer -> (long) integer).reduce((long1, long2) -> long1*long2).orElse(0L);
    }

    private boolean createCombinatorialFromUnviableSet() {
        List<Set<Assignment<T>>> potentialCombinatorialSources = invalidMatrices.stream()
                .map(CostMatrixWorkerGroupings::getAssignments)
                .filter(set -> !set.isEmpty())
                .filter(set -> !exhaustedAssignments.containsAll(set))
                .toList();
        if (!potentialCombinatorialSources.isEmpty()) {
        setUnviableSeedSet(potentialCombinatorialSources.get(0));
        } else {
            List<Set<Assignment<T>>> otherPotentialSources = unviableAssignmentCombinations.stream().filter(set -> !set.isEmpty())
                    .filter(set -> !exhaustedAssignments.containsAll(set))
                    .toList();
            if (otherPotentialSources.isEmpty()) return false;
            setUnviableSeedSet(otherPotentialSources.get(0));
        }

        TreeSet<Assignment<T>> assignmentTreeSet = putAssignmentsInRowColumnSumOrder(currentUnviableSeedSet);
        this.activeCombinatorial = new ExhuastiveIterativeCombinatorial<>(assignmentTreeSet);
        return true;
    }

    private TreeSet<Assignment<T>> putAssignmentsInRowColumnSumOrder(Set<Assignment<T>> unviableAssignmentSet) {
        Comparator<Assignment<T>> assignmentComparator = (assignment1, assignment2) -> {
            double crossedSum1 = sumRowAndColumnForAssignment(assignment1);
            double crossedSum2 = sumRowAndColumnForAssignment(assignment2);
            if (crossedSum1==crossedSum2) return assignment1.hashCode() -assignment2.hashCode();
            else return Double.compare(crossedSum1,crossedSum2);
        };

        TreeSet<Assignment<T>> assignmentTreeSet = new TreeSet<>(assignmentComparator);

        assignmentTreeSet.addAll(unviableAssignmentSet);

        return assignmentTreeSet;
    }

    private Assignment<T> findLowestRowColumnSum(CostMatrixWorkerGroupings<T> costMatrix) {
        Set<Assignment<T>> costMatrixAssignments = costMatrix.getAssignments();
        double bestSum = Double.POSITIVE_INFINITY;
        Assignment<T> lowestSummedAssignment = null;
        for (Assignment<T> currentAssignment : costMatrixAssignments) {
            double currentSum = sumRowAndColumnForAssignment(currentAssignment);
            if (currentSum < bestSum) lowestSummedAssignment = currentAssignment;
        }
        return lowestSummedAssignment;
    }

    private void checkForUnviableAssignments() {
        Set<Assignment<T>> assignments = new HashSet<>(activeCostMatrix.getAssignments());
        assignments.addAll(confirmedAssignmentSet);

        List<Set<Assignment<T>>> list = unviableAssignmentCombinations.stream()
                .filter(assignments::containsAll)
                .toList();

        if (!list.isEmpty()) {
            useUnviableAssignmentModification = true;
            bestCostMatrix = null;
        } else useUnviableAssignmentModification = false;
    }

    public Set<Assignment<T>> getAssignedTasks() {
        return confirmedAssignmentSet
                .stream()
                .filter(assignment -> !assignment.task().getClass().equals(DoNothingTask.class))
                .collect(Collectors.toUnmodifiableSet());
    }

    public void addUnviableAssignmentSet(Set<Assignment<T>> unviableSet) {
        unviableAssignmentCombinations.add(unviableSet);
        setUnviableSeedSet(unviableSet);
    }

    private void setUnviableSeedSet(Set<Assignment<T>> unviableSet) {
        if (this.currentUnviableSeedSet == null && !exhaustedAssignments.containsAll(unviableSet)) {
            this.currentUnviableSeedSet = unviableSet;
        }
    }

    public void removeUnviableAssignmentSet(Set<Assignment<T>> invalidSet) {
        unviableAssignmentCombinations.remove(invalidSet);
    }

    private boolean applyHungarianAlgorithm() {
        if (activeCostMatrix==null) {
            activeCostMatrix = computeCostMatrix();
        }

        boolean viable = activeCostMatrix.checkForRowsAndColumnsAreViable();
        if (!viable) return false;

        while (true) {

//        1. Find minimum crossings needed to cross all zeros and compare with size.
            if (activeCostMatrix.applyMinimumCrossings()) {
                // 4. Check all the assignments are valid as a set. TODO There may be a back door here where it can flip between these states...
                checkForUnviableAssignments();
                checkForProtectedGroupingViolation();
                if (useUnviableAssignmentModification || useProtectedWorkersCombinatorial) {
                    // If there are some, recurse.
                    return findRecursiveSolution();
                } else {
                    // Currently this is a redundant code block: whenever we hit an unviable assignment combination, bestCostMatrix is returned to null, and consequently we will always return the first viable one we find.
                    double sumOfAssignmentsActive = activeCostMatrix.getSumOfAssignments();
                    double sumOfAssignmentsBest = bestCostMatrix == null ? Double.POSITIVE_INFINITY : bestCostMatrix.getSumOfAssignments();
                    if (sumOfAssignmentsActive < sumOfAssignmentsBest)
                        bestCostMatrix = activeCostMatrix;
                    return true;
                }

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
        for (ProtectedWorkers<T> protectedGrouping :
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
            checkForSingleWorkerGroupings = false;
            ArrayList<TaskOffering<T>> taskCache = new ArrayList<>(unassignedTasks);
            for (TaskOffering<T> task : taskCache
            ) {
                if (task.countAvailableWorkerGroupings() == 1) {
                    assignUniqueWorkerGroupingBid(task);
                    checkForSingleWorkerGroupings = true;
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

        for (TaskOffering<T> taskOffering : unassignedTasks
        ) {
            taskOffering.removeWorkerGroupingOffer(tWorkerGrouping);
        }
    }

    private boolean computeBaseCosts() {
        for (TaskOffering<T> offering : unassignedTasks
        ) {
            offering.tenderGroupingCosts(unassignedWorkerGroupings);
        }

        for (TaskOffering<T> unassignedTask : unassignedTasks) {
            if (unassignedTask.noFiniteCostOffered()) {
                unassignedTask.tenderGroupingCosts(unassignedWorkerGroupings);
                this.viability = AllocationViability.BASE_COSTS_CONTAINED_INFINITY_COLUMN;
                return false;
            }
        }
        return true;
    }

    private CostMatrixWorkerGroupings<T> computeCostMatrix() {
        addDoNothingTasks();
        List<WorkerGrouping<T>> workerGroupings = new ArrayList<>(this.unassignedWorkerGroupings);
        List<TaskOffering<T>> taskOfferings1 = new ArrayList<>(this.unassignedTasks);

        return new CostMatrixWorkerGroupings<>(workerGroupings, taskOfferings1);
    }

    public void addProtectedWorkers(Set<ProtectedWorkers<T>> protectedWorkersSet) {
        if (protectedWorkersSet == null) return;
        this.protectedWorkersList.addAll(protectedWorkersSet);
    }

    public double getSumOfAssignmentCosts() {
        return bestCostMatrix.getSumOfAssignments();
    }

    public double sumRowAndColumnForAssignment(Assignment<T> assignment) {
        double sum = 0D;
        TaskOffering<T> task = assignment.task();
        WorkerGrouping<T> tWorkerGrouping = assignment.workerGrouping();
        for (WorkerGrouping<T> worker : this.workers) {
            sum += task.getCost(worker);
        }
        for (TaskOffering<T> taskOffering : this.taskOfferings) {
            if (taskOffering == task) continue;
            sum += taskOffering.getCost(tWorkerGrouping);
        }
        return sum;
    }

    public AllocationViability getViability() {
        return viability;
    }

    public enum AllocationViability {
        BASE_COSTS_CONTAINED_INFINITY_COLUMN,
        COMBINATORIAL_SEARCH_EXHAUSTED,
        BOTH_RECURSIVE_SEARCHES_TRIGGERED,
        LIVE
    }

}
