package com.futuredyme.Data.HungarianAuction;

import java.util.*;

public class CostMatrixWorkerGroupings<T> {
    public static final int NUMBER_OF_ARRAY_DIMENSIONS = 2;
    public static final int NEGATIVE_SEARCH_RESULT = -1;
    public static final int ROW_INDEX = 0;
    public static final int COLUMN_INDEX = 1;
    private final double[][] costs;
    private final List<WorkerGrouping<T>> workers;
    private final List<TaskOffering<T>> tasks;
    private final boolean[] rowsCrossed;
    private final boolean[] columnsCrossed;

    private final boolean[][] starredValues;
    private final boolean[][] primedValues;

    private final int size;

    enum Dimension {
        ROW,
        COLUMN
    }


    private final Map<TaskOffering<T>, WorkerGrouping<T>> assignedTasks = new HashMap<>();

    public CostMatrixWorkerGroupings(List<WorkerGrouping<T>> workerGroupings, List<TaskOffering<T>> tasks) {
        if (workerGroupings.size() != tasks.size())
            throw new IllegalArgumentException(workerGroupings + " size must equal " + tasks + " size.");

        this.size = workerGroupings.size();

        this.workers = workerGroupings;
        this.tasks = tasks;

        costs = new double[size][size];
        rowsCrossed = new boolean[size];
        columnsCrossed = new boolean[size];
        starredValues = new boolean[size][size];
        primedValues = new boolean[size][size];

        uncrossAllRowsAndColumns();

        for (int array = 0; array < size; array++) {
            double[] row = costs[array];
            Arrays.fill(row, Double.POSITIVE_INFINITY);
        }

        workerGroupings.forEach(this::addCostsToMatrix);


    }

    private void uncrossAllRowsAndColumns() {
        Arrays.fill(rowsCrossed, false);
        Arrays.fill(columnsCrossed, false);
    }

    private void unPrimeAllValues() {
        for (int row = 0; row < size; row++) {
            Arrays.fill(primedValues[row], false);
        }
    }

    private void addCostsToMatrix(WorkerGrouping<T> workerGrouping) {
        for (TaskOffering<T> task :
                tasks) {
            int row = workers.indexOf(workerGrouping);
            int column = tasks.indexOf(task);
            double cost = task.getCost(workerGrouping);
            costs[row][column] = cost;
        }
    }

    public void computeMarginalTaskCosts() {
//        For each COLUMN and ROW:
//              - find the minimum value
//              - subtract it from all the values
        normaliseDimension(Dimension.COLUMN);

        normaliseDimension(Dimension.ROW);

    }

    private void normaliseDimension(Dimension normalisedAxis) {
        int row = 0;
        int column = 0;

        for (int outer = 0; outer < this.size; outer++) {
            double lowestValueChecked = Double.MAX_VALUE;
            if (normalisedAxis == Dimension.COLUMN) column = outer;
            else row = outer;
            for (int inner = 0; inner < this.size; inner++) {
                if (normalisedAxis == Dimension.ROW) row = inner;
                else column = inner;
                double nextValue = costs[row][column];
                lowestValueChecked = Math.min(lowestValueChecked, nextValue);
            }
            for (int inner = 0; inner < this.size; inner++) {
                if (normalisedAxis == Dimension.ROW) row = inner;
                else column = inner;
                double absoluteValue = costs[row][outer];
                costs[row][outer] = absoluteValue - lowestValueChecked;
            }
        }

    }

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
                uncrossedZero = findUnCrossedZero();
                if (uncrossedZero[ROW_INDEX] == NEGATIVE_SEARCH_RESULT) {
                    columnSwappingLoop = false;
                    coveringAllZeros = false;
                }
                else
                    columnSwappingLoop = swapColumnForRow(uncrossedZero);
            }
            if (coveringAllZeros) {
                Deque<int[]> primeStarWalk = findPrimeStarWalk(uncrossedZero);
                permutationPrimesAndStars(primeStarWalk);
                uncrossAllRowsAndColumns();
                unPrimeAllValues();
            }
        }
        return false;
    }
    
    private void permutationPrimesAndStars(Deque<int[]> primeStarWalk) {
        boolean prime = true;
        while(!primeStarWalk.isEmpty()) {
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
    
    private Deque<int[]> findPrimeStarWalk(int[] uncrossedZero) {
        Deque<int[]> walkList = new ArrayDeque<>();
        walkList.push(uncrossedZero);
        boolean continuingWalk = true;
        while(continuingWalk) {
            int[] primedZero  = walkList.peek();
            if (primedZero==null)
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

    
    private boolean swapColumnForRow(int[] primedZero) {
        int row = primedZero[ROW_INDEX];
        int column = checkForStarInRow(row);
            if (column != NEGATIVE_SEARCH_RESULT) {
                columnsCrossed[column] = false;
                rowsCrossed[row] = true;
                return true;
            } else return false;
    }

    private void confirmStarredAssignments() {
        for (int row = 0; row < size; row++) {
            for (int column = 0; column < size; column++) {
                if (starredValues[row][column]) {
                    TaskOffering<T> task = tasks.get(column);
                    if (task instanceof DoNothingTask<T>) continue;
                    WorkerGrouping<T> worker = workers.get(row);
                    assignedTasks.put(task, worker);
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

    private int[] findPrimeInRow(int[] starredZero) {
        int row = starredZero[ROW_INDEX];
        for (int column = 0; column < size; column++) {
            if (primedValues[row][column]) {
                return new int[]{row, column};
            }
        }
        return new int[]{NEGATIVE_SEARCH_RESULT,NEGATIVE_SEARCH_RESULT};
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

    private int checkForStarInRow(int row) {
        for (int column = 0; column < size; column++) {
            if (starredValues[row][column]) return column;
        }
        return NEGATIVE_SEARCH_RESULT;
    }

    private int[] findUnCrossedZero() {
        for (int row = 0; row < size; row++) {
            if (rowsCrossed[row]) continue;
            for (int column = 0; column < size; column++) {
                if (columnsCrossed[column]) continue;
                if (costs[row][column] == 0) {
                    primedValues[row][column] = true;
                    return new int[]{row, column};
                }
            }
        }
        return new int[]{NEGATIVE_SEARCH_RESULT,NEGATIVE_SEARCH_RESULT};
    }


    private int countStarredValues() {
        int starCount = 0;
        for (int row = 0; row < size; row++) {
            int column = checkForStarInRow(row);
            if (column != NEGATIVE_SEARCH_RESULT) starCount++;
        }
        return starCount;
    }


    private void starSingleZeroColumns() {

        for (int column = 0; column < this.size; column++) {
            int countZeros = 0;
            int workerIndex = 0;
            for (int row = 0; row < this.size; row++) {
                if (costs[row][column] == 0D) {
                    countZeros++;
                    workerIndex = row;
                }
            }
            if (countZeros == 1 && (checkForStarInRow(workerIndex) == NEGATIVE_SEARCH_RESULT)) {
                starredValues[workerIndex][column] = true;
            }
        }
    }

    public void modifyCostsByLowestUncrossedValue() {
        double lowestUncrossedValue = Double.MAX_VALUE;
        for (int row = 0; row < this.size; row++) {
            for (int column = 0; column < this.size; column++) {
                if (!rowsCrossed[row] && !columnsCrossed[column])
                    lowestUncrossedValue = Math.min(lowestUncrossedValue, costs[row][column]);
            }
        }
        for (int row = 0; row < this.size; row++) {
            for (int column = 0; column < this.size; column++) {
                int crossingsCoefficient = -1;
                if (rowsCrossed[row]) crossingsCoefficient += 1;
                if (columnsCrossed[column]) crossingsCoefficient += 1;
                double modifiedValue = costs[row][column] + (crossingsCoefficient * lowestUncrossedValue);
                costs[row][column] = modifiedValue;
            }
        }

    }

    public Map<TaskOffering<T>, WorkerGrouping<T>> getAssignments() {
        return Collections.unmodifiableMap(assignedTasks);
    }
}
