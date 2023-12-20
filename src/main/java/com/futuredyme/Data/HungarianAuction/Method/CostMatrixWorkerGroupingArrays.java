package com.futuredyme.Data.HungarianAuction.Method;

import com.futuredyme.Data.HungarianAuction.TaskElements.DoNothingTask;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * <ul>
 * <li>
 *      Designed to have no memory.
 * </li>
 * <li>
 *      Carries out one set of assignment decisions on the basis of the supplied data.
 * </li>
 * </ul>
 */
public class CostMatrixWorkerGroupingArrays<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> implements CostMatrixWorkerGroupings<T, W> {
    public static final int NUMBER_OF_ARRAY_DIMENSIONS = 2;
    public static final int NEGATIVE_SEARCH_RESULT = -1;
    public static final int ROW_INDEX = 0;
    public static final int COLUMN_INDEX = 1;
    private static final AtomicInteger matrixCounter = new AtomicInteger();
    private static final double NO_ASSIGNMENTS_MADE = -1;
    private final int id;
    private final double[][] costsWorkerTask;
    private final List<WorkerGrouping<T,W>> workers;
    private final List<TaskRequest<T,W>> tasks;
    private final boolean[] rowsCrossed;
    private final boolean[] columnsCrossed;

    private final boolean[][] starredValues;
    private final boolean[][] primedValues;

    private final int size;
    private final Set<Assignment<T,W>> assignedTasks = new HashSet<>();

    public CostMatrixWorkerGroupingArrays(List<WorkerGrouping<T,W>> workerGroupings, List<TaskRequest<T,W>> tasks) {
        if (workerGroupings.size() != tasks.size())
            throw new IllegalArgumentException(workerGroupings.size() + " worker groupings must equal " + tasks.size() + " tasks.");

        this.size = workerGroupings.size();

        this.workers = List.copyOf(workerGroupings);
        this.tasks = List.copyOf(tasks);

        costsWorkerTask = new double[size][size];
        rowsCrossed = new boolean[size];
        columnsCrossed = new boolean[size];
        starredValues = new boolean[size][size];
        primedValues = new boolean[size][size];

        uncrossAllRowsAndColumns();

        for (int array = 0; array < size; array++) {
            double[] row = costsWorkerTask[array];
            Arrays.fill(row, Double.POSITIVE_INFINITY);
        }
        workers.forEach(this::addCostsToMatrix);
        id = matrixCounter.getAndIncrement();
    }

    private void uncrossAllRowsAndColumns() {
        Arrays.fill(rowsCrossed, false);
        Arrays.fill(columnsCrossed, false);
    }

    private void addCostsToMatrix(WorkerGrouping<T,W> workerGrouping) {
        for (TaskRequest<T,W> task :
                tasks) {
            int workerIndex = workers.indexOf(workerGrouping);
            int taskIndex = tasks.indexOf(task);
            double cost = task.getCost(workerGrouping);
            costsWorkerTask[workerIndex][taskIndex] = cost;
        }
    }


    private CostMatrixWorkerGroupingArrays(double[][] costsWorkerTask, List<WorkerGrouping<T,W>> workers, List<TaskRequest<T,W>> tasks, boolean[] rowsCrossed, boolean[] columnsCrossed, boolean[][] starredValues, boolean[][] primedValues, int size) {
        this.id = matrixCounter.getAndIncrement();
        this.costsWorkerTask = costsWorkerTask;
        this.workers = workers;
        this.tasks = tasks;
        this.rowsCrossed = rowsCrossed;
        this.columnsCrossed = columnsCrossed;
        this.starredValues = starredValues;
        this.primedValues = primedValues;
        this.size = size;
    }

    @Override
    public boolean checkRowsAndColumnsAreViable() {
        int arraysToCheck = this.size * 2;
        int[] viableDimensions = new int[arraysToCheck];
        for (int row = 0; row < size; row++) {
            for (int column = 0; column < size; column++) {
                if (costsWorkerTask[row][column] == Double.POSITIVE_INFINITY) {
                    if (++viableDimensions[row] == size) return false;
                    if (++viableDimensions[size + column] == size) return false;
                }
            }
        }
//        for (int anyCount : viableDimensions) {
//            if (anyCount == size) return false;
//        }
        return true;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public double getAssignmentCost(Assignment<T,W> assignment) {
        int workerIndex = workers.indexOf(assignment.workerGrouping());
        int taskIndex = tasks.indexOf(assignment.task());
        if (workerIndex < 0 || taskIndex < 0) return -1D;
        return costsWorkerTask[workerIndex][taskIndex];
    }

    @Override
    public CostMatrixWorkerGroupings<T,W> cloneMatrix() {
        double[][] clonedCostsWorkerTasks = new double[this.size][this.size];
        for (int i = 0; i < this.costsWorkerTask.length; i++) {
            clonedCostsWorkerTasks[i] = costsWorkerTask[i].clone();
        }
        boolean[][] clonedStarredValues = new boolean[this.size][this.size];
        for (int i = 0; i < this.starredValues.length; i++) {
            clonedStarredValues[i] = this.starredValues[i].clone();
        }
        boolean[][] clonedPrimedValues = new boolean[this.size][this.size];
        for (int i = 0; i < this.primedValues.length; i++) {
            clonedPrimedValues[i] = this.primedValues[i].clone();
        }

        return new CostMatrixWorkerGroupingArrays<>(
                clonedCostsWorkerTasks,
                this.workers,
                this.tasks,
                this.rowsCrossed.clone(),
                this.columnsCrossed.clone(),
                clonedStarredValues,
                clonedPrimedValues,
                this.size
        );
    }

    @Override
    public void computeMarginalTaskCosts() {
//        For each COLUMN and ROW:
//              - find the minimum value
//              - subtract it from all the values
        normaliseDimension(Dimension.TASK);

        normaliseDimension(Dimension.WORKER);

    }

    private void normaliseDimension(Dimension normalisedAxis) {
        int worker = 0;
        int task = 0;

        for (int outer = 0; outer < this.size; outer++) {
            double lowestValueChecked = Double.MAX_VALUE;
            if (normalisedAxis == Dimension.TASK) task = outer;
            else worker = outer;
            for (int inner = 0; inner < this.size; inner++) {
                if (normalisedAxis == Dimension.TASK) worker = inner;
                else task = inner;
                double nextValue = costsWorkerTask[worker][task];
                lowestValueChecked = Math.min(lowestValueChecked, nextValue);
            }
            for (int inner = 0; inner < this.size; inner++) {
                if (normalisedAxis == Dimension.TASK) worker = inner;
                else task = inner;
                double absoluteValue = costsWorkerTask[worker][task];
                costsWorkerTask[worker][task] = absoluteValue - lowestValueChecked;
            }
        }

    }

    @Override
    public boolean applyMinimumCrossings() {
        uncrossAllRowsAndColumns();
        starSingleZeroColumns();

        if (countStarredValues() == size) {
            confirmStarredAssignments();
            return true;
        }

        boolean coveringAllZeros = true;
        int[] uncrossedZero = new int[NUMBER_OF_ARRAY_DIMENSIONS];
        while (coveringAllZeros) {
            crossStarredColumns();
            boolean columnSwappingLoop = true;
            while (columnSwappingLoop) {
                // Todo make this function more efficient
                uncrossedZero = findUnCrossedZero();
                if (uncrossedZero[ROW_INDEX] == NEGATIVE_SEARCH_RESULT) {
                    columnSwappingLoop = false;
                    coveringAllZeros = false;
                } else
                    columnSwappingLoop = swapColumnForRow(uncrossedZero);
            }
            if (coveringAllZeros) {
                Deque<int[]> primeStarWalk = findPrimeStarWalk(uncrossedZero);
                permutationPrimesAndStars(primeStarWalk);
                uncrossAllRowsAndColumns();
                unPrimeAllValues();
            }
        }
        if (countStarredValues() == size) {
            confirmStarredAssignments();
            return true;
        }
        return false;
    }

    private void starSingleZeroColumns() {

        for (int task = 0; task < this.size; task++) {
            int countZeros = 0;
            int workerIndex = 0;
            for (int worker = 0; worker < this.size; worker++) {
                if (costsWorkerTask[worker][task] == 0D) {
                    countZeros++;
                    workerIndex = worker;
                }
            }
            if (countZeros == 1 && (checkForStarInRow(workerIndex) == NEGATIVE_SEARCH_RESULT)) {
                starredValues[workerIndex][task] = true;
            }
        }
    }

    private int countStarredValues() {
        int starCount = 0;
        for (int row = 0; row < size; row++) {
            int column = checkForStarInRow(row);
            if (column != NEGATIVE_SEARCH_RESULT) starCount++;
        }
        return starCount;
    }

    private void confirmStarredAssignments() {
        for (int row = 0; row < size; row++) {
            for (int column = 0; column < size; column++) {
                if (starredValues[row][column]) {
                    TaskRequest<T,W> task = tasks.get(column);
                    if (task instanceof DoNothingTask<T,W>) continue;
                    WorkerGrouping<T,W> worker = workers.get(row);
                    assignedTasks.add(new Assignment<>(task, worker));
                }
            }
        }
    }

    private void crossStarredColumns() {
        for (int row = 0; row < size; row++) {
            for (int column = 0; column < size; column++) {
                if (starredValues[row][column]) columnsCrossed[column] = true;
            }
        }
    }

    private int[] findUnCrossedZero() {
        for (int worker = 0; worker < size; worker++) {
            if (rowsCrossed[worker]) continue;
            for (int task = 0; task < size; task++) {
                if (columnsCrossed[task]) continue;
                if (costsWorkerTask[worker][task] == 0) {
                    primedValues[worker][task] = true;
                    return new int[]{worker, task};
                }
            }
        }
        return new int[]{NEGATIVE_SEARCH_RESULT, NEGATIVE_SEARCH_RESULT};
    }

    private boolean swapColumnForRow(int[] primedZero) {
        int row = primedZero[ROW_INDEX];
        int column = checkForStarInRow(row);
        if (column != NEGATIVE_SEARCH_RESULT) {
            columnsCrossed[column] = false;
            rowsCrossed[row] = true;
            return true;
        } else return false;
    }

    private Deque<int[]> findPrimeStarWalk(int[] uncrossedZero) {
        Deque<int[]> walkList = new ArrayDeque<>();
        walkList.push(uncrossedZero);
        boolean continuingWalk = true;
        while (continuingWalk) {
            int[] primedZero = walkList.peek();
            if (primedZero == null)
                throw new IllegalArgumentException("Uncrossed zero cannot be null." + this);
            int[] nextStarredZero = findStarInColumn(primedZero);
            if (nextStarredZero[ROW_INDEX] == NEGATIVE_SEARCH_RESULT) continuingWalk = false;
            else {
                walkList.push(nextStarredZero);
                int[] nextPrimeZero = findPrimeInRow(nextStarredZero);
                walkList.push(nextPrimeZero);
            }
        }
        return walkList;
    }

    private void permutationPrimesAndStars(Deque<int[]> primeStarWalk) {
        boolean prime = true;
        while (!primeStarWalk.isEmpty()) {
            int[] nextValue = primeStarWalk.poll();
            int row = nextValue[ROW_INDEX];
            int column = nextValue[COLUMN_INDEX];
            if (prime) {
                primedValues[row][column] = false;
                starredValues[row][column] = true;
                prime = false;
            } else {
                starredValues[row][column] = false;
                prime = true;
            }
        }
    }

    private void unPrimeAllValues() {
        for (int row = 0; row < size; row++) {
            Arrays.fill(primedValues[row], false);
        }
    }

    private int checkForStarInRow(int row) {
        for (int column = 0; column < size; column++) {
            if (starredValues[row][column]) return column;
        }
        return NEGATIVE_SEARCH_RESULT;
    }

    private int[] findStarInColumn(int[] primedColumn) {
        int column = primedColumn[COLUMN_INDEX];
        for (int row = 0; row < size; row++) {
            if (starredValues[row][column]) {
                return new int[]{row, column};
            }
        }
        return new int[]{NEGATIVE_SEARCH_RESULT, NEGATIVE_SEARCH_RESULT};
    }

    private int[] findPrimeInRow(int[] starredZero) {
        int row = starredZero[ROW_INDEX];
        for (int column = 0; column < size; column++) {
            if (primedValues[row][column]) {
                return new int[]{row, column};
            }
        }
        return new int[]{NEGATIVE_SEARCH_RESULT, NEGATIVE_SEARCH_RESULT};
    }

    @Override
    public boolean modifyCostsByLowestUncrossedValue() {
        double lowestUncrossedValue = Double.MAX_VALUE;
        for (int worker = 0; worker < this.size; worker++) {
            for (int task = 0; task < this.size; task++) {
                if (!rowsCrossed[worker] && !columnsCrossed[task])
                    lowestUncrossedValue = Math.min(lowestUncrossedValue, costsWorkerTask[worker][task]);
            }
        }
        boolean anyFiniteValuesUncrossed = false;
        for (int worker = 0; worker < this.size; worker++) {
            for (int task = 0; task < this.size; task++) {
                if (costsWorkerTask[worker][task] == Double.POSITIVE_INFINITY)
                    continue;
                int crossingsCoefficient = -1;
                if (rowsCrossed[worker]) crossingsCoefficient += 1;
                if (columnsCrossed[task]) crossingsCoefficient += 1;
                anyFiniteValuesUncrossed = anyFiniteValuesUncrossed || crossingsCoefficient != 0;
                double modifiedValue = costsWorkerTask[worker][task] + (crossingsCoefficient * lowestUncrossedValue);
                costsWorkerTask[worker][task] = modifiedValue;
            }
        }

        if (lowestUncrossedValue != Double.MAX_VALUE && anyFiniteValuesUncrossed) return true;
        return false;
    }

    @Override
    public Set<Assignment<T,W>> getAssignments() {
        return Collections.unmodifiableSet(assignedTasks);
    }

    @Override
    public void overrideAssignmentCost(Assignment<T,W> invalidAssignment, double cost) {
        int taskIndex = tasks.indexOf(invalidAssignment.task());
        int workerIndex = workers.indexOf(invalidAssignment.workerGrouping());
        if (taskIndex < 0 || workerIndex < 0)
            return;
        costsWorkerTask[workerIndex][taskIndex] = cost;
    }

    @Override
    public double getSumOfAssignments() {
        if (assignedTasks.isEmpty()) return NO_ASSIGNMENTS_MADE;
        double sum = 0.0;
        for (Assignment<T,W> assignedTask : assignedTasks) {
            double trueAssignmentCost = getTrueAssignmentCost(assignedTask);
            sum += trueAssignmentCost;
        }
        return sum;
    }

    private double getTrueAssignmentCost(Assignment<T,W> assignment) {

        double cost = assignment.task().getCost(assignment.workerGrouping());

        return cost;
    }

    enum Dimension {
        WORKER,
        TASK
    }
}
