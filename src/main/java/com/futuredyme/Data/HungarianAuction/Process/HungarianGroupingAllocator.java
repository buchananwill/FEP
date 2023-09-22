package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Utils.CartesianProduct;
import com.futuredyme.Utils.ExhuastiveIterativeCombinatorial;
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
    private final List<TaskRequest<T>> taskRequests;
    private final int taskSize;
    private long maxTheoreticalAssignments = -1;

    private final Set<WorkerGrouping<T>> unassignedWorkerGroupings = new HashSet<>();
    private final Set<TaskRequest<T>> unassignedTasks = new HashSet<>();

    private final Set<Assignment<T>> confirmedAssignmentSet = new HashSet<>();

    private final Set<Set<Assignment<T>>> unviableAssignmentCombinations = new HashSet<>();
    private ExhuastiveIterativeCombinatorial<Assignment<T>> activeCombinatorial = null;
    private final Set<Assignment<T>> exhaustedAssignments = new HashSet<>();
    private final List<ProtectedWorkers<T>> protectedWorkersList = new ArrayList<>();
    private boolean useUnviableAssignmentModification = false;
    private boolean useProtectedWorkersCombinatorial = false;
    private boolean iterateSearch = false;
    private final Set<CostMatrixWorkerGroupings<T>> invalidMatrices = new TreeSet<>(Comparator.comparing(CostMatrixWorkerGroupings::getId));
    private CartesianProduct<Set<WorkerGrouping<T>>> cartProdProtectWorkers;
    private AllocationViability viability;
    private Set<Assignment<T>> currentUnviableSeedSet;


    public HungarianGroupingAllocator(List<WorkerGrouping<T>> workers, List<TaskRequest<T>> taskRequests, int taskSize) {
        this.workers = Collections.unmodifiableList(workers);
        this.taskRequests = Collections.unmodifiableList(taskRequests);
        this.taskSize = taskSize;
        unassignedWorkerGroupings.addAll(workers);
        unassignedTasks.addAll(taskRequests);

//        * 1. Iterate through each task, asking the list of workerGrouping for their price. DONE
        boolean allocationViability = computeBaseCosts();

        if (allocationViability) {
//        * 2. If any tasks can only be performed by a single worker, assign those, and remove the worker from the pool. DONE
//        * 3. Continue to repeat step 2 until a complete pass is made with no assignments. DONE


//        * 4. Adding the remaining tasks to a pool. DONE (It's whatever is left in the set.)
//        * 5. Create a pool of workerGroupings. DONE (Same as above.)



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
        boolean outcome = solveCostMatrix();

        if (outcome)
            confirmAssignments();
        if (confirmedAssignmentSet.isEmpty())
            outcome = false;
//        * 9. Get assignments from the relative cost matrix, add them to the assignedTasks map.
        while (iterateSearch) {
            outcome = iterateSolution();
        }
        return outcome;
    }

    private void confirmAssignments() {
        Set<Assignment<T>> assignments = bestCostMatrix.getAssignments();
        for (Assignment<T> assignment :
                assignments) {
            TaskRequest<T> task = assignment.task();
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

    private boolean iterateSolution() {
        boolean outcome = false;

        if (useProtectedWorkersCombinatorial && useUnviableAssignmentModification) {
            this.viability = AllocationViability.BOTH_RECURSIVE_SEARCHES_TRIGGERED;
            iterateSearch = false;
            return outcome;
        }

        if (maxTheoreticalAssignments < 0) {
            maxTheoreticalAssignments = computeTheoreticalMaxAssignmentsPermuations();
        }

        if(exhaustedAssignments.size() == maxTheoreticalAssignments || maxTheoreticalAssignments == 0) {
            this.viability = AllocationViability.COMBINATORIAL_SEARCH_EXHAUSTED;
            iterateSearch = false;
            confirmedAssignmentSet.clear();
            return outcome;
        }

        if (useUnviableAssignmentModification) {

            boolean recursiveLoop = true;

            while (recursiveLoop) {


                this.invalidMatrices.add(this.activeCostMatrix);

                // There might be a mathematically rigorous way to optimise this search, but for now:
                // TODO: run deeper empirical analysis of voiding the lowest column/row sum assignment only. Could be a shortcut to 2nd most optimal.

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
                    this.activeCostMatrix = computeCostMatrix();
                    // 2. Add the assignments that have been exhausted.
                    Set<Assignment<T>> nextAssignmentsToOverride = new HashSet<>(exhaustedAssignments);
                    Set<Assignment<T>> nextCombination = this.activeCombinatorial.getNextCombination();
                    if (nextCombination == null) {
                        iterateSearch = false;
                        return false;
                    }
                    // It has to have untested assignments to disallow.
                    if (!nextAssignmentsToOverride.containsAll(nextCombination)) {
                        nextAssignmentsToOverride.addAll(nextCombination);
                        nextAssignmentsToOverride.removeIf(confirmedAssignmentSet::contains);
                        if (nextAssignmentsToOverride.isEmpty())
                            continue;
                        nextAssignmentsToOverride.forEach(assignment -> activeCostMatrix.overrideAssignmentCost(assignment, Double.POSITIVE_INFINITY));
                        activeCostMatrix.computeMarginalTaskCosts();
                        // It also has to still be a viable matrix.
                        if (activeCostMatrix.checkRowsAndColumnsAreViable()) {
                            // Then we can solve this matrix.
                            getNextUnviableAssignmentCombination = false;
                        }
                    }
                }



                outcome = solveCostMatrix();
                if (outcome) {
                    recursiveLoop = false;
                    iterateSearch =false;
                }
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
            Set<TaskRequest<T>> doNothingTasks = unassignedTasks.stream()
                    .filter(taskOffering -> taskOffering.getClass() == DoNothingTask.class)
                    .limit(workersOmitted)
                    .collect(Collectors.toSet());
            unassignedTasks.removeAll(doNothingTasks);


            this.activeCostMatrix = computeCostMatrix();
            activeCostMatrix.computeMarginalTaskCosts();

            outcome = solveCostMatrix();

        }

        return outcome;
}

    private boolean checkCombinatorialState() {
        if (this.activeCombinatorial == null) {
            return createCombinatorialFromUnviableSet();
        } else if (activeCombinatorial.hasNextCombination()) {
            return true;
        } else if (!activeCombinatorial.hasNextCombination()) {
            Set<Assignment<T>> elementSet = activeCombinatorial.getElementSet();
            exhaustedAssignments.addAll(elementSet);
            currentUnviableSeedSet = null;
            return createCombinatorialFromUnviableSet();
        } else throw new IllegalStateException("What else could have happened? Combinatorial error.");
    }

    private long computeTheoreticalMaxAssignmentsPermuations() {
        int workerChoiceCount = workers.size();
        int realTaskCount = taskRequests.size();
        if (realTaskCount==0) return 0L;
        long product = 1;
        for (int choice = 0; choice < realTaskCount; choice++) {
            product *= (workerChoiceCount - choice);
        }
        return product;
    }

    private boolean createCombinatorialFromUnviableSet() {
        if (exhaustedAssignments.size() == maxTheoreticalAssignments) {
            this.viability = AllocationViability.COMBINATORIAL_SEARCH_EXHAUSTED;
            return false;
        }
        unviableAssignmentCombinations.add(confirmedAssignmentSet);

        expungeDepletedMatrices();

        List<Set<Assignment<T>>> potentialCombinatorialSources = invalidMatrices.stream()
                .map(CostMatrixWorkerGroupings::getAssignments)
                .toList();

        // If we need further assignment sets to try, work through the combinatorial of all subsets from this first unviable set.
        if (!potentialCombinatorialSources.isEmpty()) {
            setUnviableSeedSet(potentialCombinatorialSources.get(0));
        } else {
            expungeDepletedUnviableSets();

            List<Set<Assignment<T>>> otherPotentialSources =
                    unviableAssignmentCombinations.stream()
                    .toList();
            if (!otherPotentialSources.isEmpty()) {
                setUnviableSeedSet(otherPotentialSources.get(0));
            } else {
                boolean success = generateCombinatorialFromUntestedAssignments();
                if (!success) return false;
            }
        }

        if (currentUnviableSeedSet==null || currentUnviableSeedSet.isEmpty())
            return false;
        TreeSet<Assignment<T>> assignmentTreeSet = putAssignmentsInRowColumnSumOrder(currentUnviableSeedSet);
        this.activeCombinatorial = new ExhuastiveIterativeCombinatorial<>(assignmentTreeSet);
        return true;
    }

    private boolean generateCombinatorialFromUntestedAssignments() {
        Set<Assignment<T>> assignmentSet = new HashSet<>();
        Deque<TaskRequest<T>> taskList = new ArrayDeque<>(taskRequests);
        Deque<WorkerGrouping<T>> workerGroupingList = new ArrayDeque<>(workers);
        while (!taskList.isEmpty()) {
            TaskRequest<T> taskRequest = taskList.poll();
            int safetyCounter = 0;
            while (!workerGroupingList.isEmpty()) {
                WorkerGrouping<T> workerGrouping = workerGroupingList.poll();
                Assignment<T> tAssignment = new Assignment<>(taskRequest, workerGrouping);
                if (exhaustedAssignments.contains(tAssignment)) {
                    workerGroupingList.add(workerGrouping);
                    safetyCounter++;
                } else {
                    assignmentSet.add(tAssignment);
                }
                if (safetyCounter > workerGroupingList.size()) break;
            }
        }
        if (assignmentSet.isEmpty())
            return false;
        setUnviableSeedSet(assignmentSet);
        return true;
    }

    private void expungeDepletedUnviableSets() {
        Set<Set<Assignment<T>>> assignmentCombinationsToCull = new HashSet<>();
        unviableAssignmentCombinations.stream()
                .filter(set -> set.isEmpty() || exhaustedAssignments.containsAll(set))
                .forEach(assignmentCombinationsToCull::add);
        unviableAssignmentCombinations.removeAll(assignmentCombinationsToCull);
    }

    private void expungeDepletedMatrices() {
        Set<CostMatrixWorkerGroupings<T>> matricesToCull = new HashSet<>();

        // Cull the empty matrices
        invalidMatrices.stream().filter(costMatrix -> costMatrix.getAssignments().isEmpty()).forEach(matricesToCull::add);
        invalidMatrices.removeAll(matricesToCull);
        matricesToCull.clear();

        // The cull matrices whose assignment sets are completely mined.
        invalidMatrices.stream().filter(costMatrix -> exhaustedAssignments.containsAll(costMatrix.getAssignments())).forEach(matricesToCull::add);
        invalidMatrices.removeAll(matricesToCull);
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
    }

    private void setUnviableSeedSet(Set<Assignment<T>> unviableSet) {
            this.currentUnviableSeedSet = unviableSet;
    }

    public void removeUnviableAssignmentSet(Set<Assignment<T>> invalidSet) {
        unviableAssignmentCombinations.remove(invalidSet);
    }

    private boolean solveCostMatrix() {
        if (activeCostMatrix==null) {
            activeCostMatrix = computeCostMatrix();
        }

        boolean viable = activeCostMatrix.checkRowsAndColumnsAreViable();
        if (!viable) {
            if (exhaustedAssignments.size() == maxTheoreticalAssignments) {
                this.viability = AllocationViability.COMBINATORIAL_SEARCH_EXHAUSTED;
                iterateSearch = false;
            }
            return false;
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
                checkForProtectedGroupingViolation();
                if (useUnviableAssignmentModification || useProtectedWorkersCombinatorial) {
                    // If there are some, we will need to break this loop and try the iteration of matrix generation.
                    iterateSearch = true;
                    beginIterating = true;
                    checkForSolution = false;
                } else {
                    // When none of the viability conditions are breached, return true, so we can confirm these assignments.
                    double sumOfAssignmentsActive = activeCostMatrix.getSumOfAssignments();
                    double sumOfAssignmentsBest = bestCostMatrix == null ? Double.POSITIVE_INFINITY : bestCostMatrix.getSumOfAssignments();
                    if (sumOfAssignmentsActive < sumOfAssignmentsBest)
                        bestCostMatrix = activeCostMatrix;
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

    private void checkForProtectedGroupingViolation() {
        Set<Assignment<T>> proposedAssignments = new HashSet<>(activeCostMatrix.getAssignments());
        Set<Assignment<T>> assignmentsWithProxiesMappedBack = proposedAssignments.stream().map(proposedAssignment ->
        {
            TaskRequest<T> task = proposedAssignment.task();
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
            ArrayList<TaskRequest<T>> taskCache = new ArrayList<>(unassignedTasks);
            for (TaskRequest<T> task : taskCache
            ) {
                if (task.countAvailableWorkerGroupings() == 1) {
                    assignUniqueWorkerGroupingBid(task);
                    checkForSingleWorkerGroupings = true;
                }
            }
        }
    }

    private void assignUniqueWorkerGroupingBid(TaskRequest<T> task) {
        Map<WorkerGrouping<T>, TaskCost> workerMap = task.getWorkerGroupingMap();
        WorkerGrouping<T> singleWorkerGrouping = workerMap.keySet().stream().findFirst().orElseThrow();
        assignTask(task, singleWorkerGrouping);
    }

    private void assignTask(TaskRequest<T> task, WorkerGrouping<T> tWorkerGrouping) {
        confirmedAssignmentSet.add(new Assignment<>(task, tWorkerGrouping));
        unassignedTasks.remove(task);
        unassignedWorkerGroupings.remove(tWorkerGrouping);

        for (TaskRequest<T> taskRequest : unassignedTasks
        ) {
            taskRequest.removeWorkerGroupingOffer(tWorkerGrouping);
        }
    }

    private boolean computeBaseCosts() {
        for (TaskRequest<T> offering : unassignedTasks
        ) {
            offering.tenderGroupingCosts(unassignedWorkerGroupings);
        }

        for (TaskRequest<T> unassignedTask : unassignedTasks) {
            if (unassignedTask.noFiniteCostOffered()) {
                unassignedTask.tenderGroupingCosts(unassignedWorkerGroupings);
                this.viability = AllocationViability.BASE_COSTS_CONTAINED_INFINITY_COLUMN;
                return false;
            }
        }
        return true;
    }

    private CostMatrixWorkerGroupings<T> computeCostMatrix() {
        //        * 6. If there are more workerGroupings than tasks, add additional tasks which will have a cost of zero. DONE.
//        TODO needs to safely return a failure if there are more tasks than available workers.
        confirmedAssignmentSet.clear();
        unassignedWorkerGroupings.clear();
        unassignedWorkerGroupings.addAll(workers);
        unassignedTasks.clear();
        unassignedTasks.addAll(taskRequests);
        removeSingleWorkerGroupingTasks();
        addDoNothingTasks();
        List<WorkerGrouping<T>> workerGroupings = new ArrayList<>(this.unassignedWorkerGroupings);
        List<TaskRequest<T>> taskOfferings1 = new ArrayList<>(this.unassignedTasks);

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
        TaskRequest<T> task = assignment.task();
        WorkerGrouping<T> tWorkerGrouping = assignment.workerGrouping();
        for (WorkerGrouping<T> worker : this.workers) {
            sum += task.getCost(worker);
        }
        for (TaskRequest<T> taskRequest : this.taskRequests) {
            if (taskRequest == task) continue;
            sum += taskRequest.getCost(tWorkerGrouping);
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
