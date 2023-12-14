package com.futuredyme.Data.HungarianAuction.Method;

import com.futuredyme.Data.HungarianAuction.TaskElements.DoNothingTask;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskRequest;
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
public class CostMatrixWorkerGroupingMaps<T> implements CostMatrixWorkerGroupings<T> {

    private static final Cell<Double> CELL_NOT_FOUND = new Cell<>(-1, -1, Double.NaN);
    public static final int NEGATIVE_SEARCH_RESULT = -1;

    private static final AtomicInteger matrixCounter = new AtomicInteger();
    private static final double NO_ASSIGNMENT_MADE = -1;
    private final int id;


    private final List<List<Cell<Double>>> costsWorkerTaskCellTable;

    private final Set<Cell<Double>> cellsInCostOrder = new TreeSet<>(getCellValueComparatorIgnoresId());
    private final List<WorkerGrouping<T>> workers;
    private final Map<WorkerGrouping<T>, Integer> workerIndexMap = new HashMap<>();
    private final List<TaskRequest<T>> tasks;
    private final Map<TaskRequest<T>, Integer> taskIndexMap = new HashMap<>();

    private final Set<Integer> rowsCrossedSet = new TreeSet<>();

    private final Set<Integer> columnsCrossedSet = new TreeSet<>();

    private final Set<Cell<Double>> starredCellSet = new HashSet<>();

    private final Set<Cell<Double>> primedCellSet = new HashSet<>();
    private final int size;
    private final Set<Assignment<T>> assignedTasks = new HashSet<>();
    private final Set<Integer> viableWorkerRows = new TreeSet<>();
    private final Set<Integer> viableTaskColumns = new TreeSet<>();

    public CostMatrixWorkerGroupingMaps(List<WorkerGrouping<T>> workerGroupings, List<TaskRequest<T>> tasks) {
        if (workerGroupings.size() != tasks.size())
            throw new IllegalArgumentException(workerGroupings.size() + " worker groupings must equal " + tasks.size() + " tasks.");

        this.size = workerGroupings.size();

        // Index maps
        this.workers = List.copyOf(workerGroupings);
        mapWorkerIndices(workerGroupings);
        this.tasks = List.copyOf(tasks);
        mapTaskIndices(tasks);

        // ListList for a Table
        costsWorkerTaskCellTable = new ArrayList<>(size);

        uncrossAllRowsAndColumns();

        initToInfinityEveryCell();

        workers.forEach(this::addCostsToMatrix);
        id = matrixCounter.incrementAndGet();
        if (cellsInCostOrder.size() != size*size) throw new IllegalStateException("Missing cells in Treeset " + this + this.cellsInCostOrder);
    }

    private void mapWorkerIndices(List<WorkerGrouping<T>> workerGroupings) {
        for (int i = 0; i < workerGroupings.size(); i++) {
            workerIndexMap.put(workerGroupings.get(i), i);
        }
    }

    private void mapTaskIndices(List<TaskRequest<T>> tasks) {
        for (int i = 0; i < tasks.size(); i++) {
            taskIndexMap.put(tasks.get(i), i);
        }
    }

    private void uncrossAllRowsAndColumns() {
        rowsCrossedSet.clear();
        columnsCrossedSet.clear();
    }

    private void initToInfinityEveryCell() {
        for (int rowIndex = 0; rowIndex < size; rowIndex++) {
            List<Cell<Double>> costTaskList = new ArrayList<>(size);
            for (int columnIndex = 0; columnIndex < size; columnIndex++) {
                Cell<Double> doubleCell = new Cell<>(rowIndex, columnIndex, Double.POSITIVE_INFINITY);
                costTaskList.add(doubleCell);
                cellsInCostOrder.add(doubleCell);
            }
            costsWorkerTaskCellTable.add(costTaskList);
        }
    }

    private void addCostsToMatrix(WorkerGrouping<T> workerGrouping) {
        for (TaskRequest<T> task :
                tasks) {
            int workerIndex = workerIndexMap.get(workerGrouping);
            int taskIndex = taskIndexMap.get(task);
            double cost = task.getCost(workerGrouping);
            Cell<Double> doubleCell = costsWorkerTaskCellTable.get(workerIndex).get(taskIndex);
            doubleCell.setValue(cost);
            cellsInCostOrder.add(doubleCell);
            if (cost != Double.POSITIVE_INFINITY) {
                viableWorkerRows.add(workerIndex);
                viableTaskColumns.add(taskIndex);
            }
        }
    }

    private CostMatrixWorkerGroupingMaps(
            List<WorkerGrouping<T>> workers,
            List<TaskRequest<T>> tasks,
            Set<Integer> rowsCrossedSet,
            Set<Integer> columnsCrossedSet,
            int size,
            Set<Cell<Double>> primedValueSet,
            Set<Cell<Double>> starredValueSet,
            List<List<Cell<Double>>> costsWorkerTaskCellTable,
            Set<Cell<Double>> allCells) {
        this.id = matrixCounter.incrementAndGet();
        this.costsWorkerTaskCellTable = costsWorkerTaskCellTable;
        this.cellsInCostOrder.addAll(allCells);
//        costsWorkerTaskCellTable.stream().flatMap(List::stream).forEach(cellsInCostOrder::add);
        this.workers = workers;
        mapWorkerIndices(workers);
        this.tasks = tasks;
        mapTaskIndices(tasks);


                this.rowsCrossedSet.addAll(rowsCrossedSet);
                this.columnsCrossedSet.addAll(columnsCrossedSet);
        this.primedCellSet.addAll(primedValueSet);

        this.starredCellSet.addAll(starredValueSet);

        this.size = size;

    }

    private Comparator<? super Cell<Double>> getCellValueComparatorIgnoresId() {
        Comparator<Cell<Double>> cellHashComparator = Comparator.comparingInt(Cell::hashCode);
        Comparator<Cell<Double>> valueComparator = Comparator.comparingDouble(Cell::getValue);
        Comparator<Cell<Double>> rowComparator = Comparator.comparingInt(Cell::getRow);
        Comparator<Cell<Double>> columnComparator = Comparator.comparingInt(Cell::getColumn);
        return cellHashComparator
                .thenComparing(valueComparator)
                .thenComparing(rowComparator)
                .thenComparing(columnComparator);
    }

    @Override
    public boolean checkRowsAndColumnsAreViable() {
        int arraysToCheck = this.size * 2;
        int[] viableDimensions = new int[arraysToCheck];
        for (int row = 0; row < size; row++) {
            for (int column = 0; column < size; column++) {
                if (costsWorkerTaskCellTable.get(row).get(column).getValue() == Double.POSITIVE_INFINITY) {
                    if (++viableDimensions[row] == size) return false;
                    if (++viableDimensions[size + column] == size) return false;
                }
            }
//        return viableWorkerRows.size() == size && viableTaskColumns.size() == size;
        }
        return true;
    }

    @Override
    public int getId() {
        return id;
    }

    // TODO return more explicit error codes for not found indices.
    @Override
    public double getAssignmentCost(Assignment<T> assignment) {
        Integer workerIndex = workerIndexMap.get(assignment.workerGrouping());
        Integer taskIndex = taskIndexMap.get(assignment.task());
        if (workerIndex == null || taskIndex == null) return -NO_ASSIGNMENT_MADE;
        return costsWorkerTaskCellTable.get(workerIndex).get(taskIndex).getValue();
    }

    @Override
    public CostMatrixWorkerGroupings<T> cloneMatrix() {


        List<List<Cell<Double>>> clonedCostWorkerTaskTable = new ArrayList<>(size);
        Set<Cell<Double>> allCells = new HashSet<>();

        for (int workerIndex = 0; workerIndex < size; workerIndex++) {
            List<Cell<Double>> cellArrayList = new ArrayList<>(size);
            clonedCostWorkerTaskTable.add(cellArrayList);
            for (int taskIndex = 0; taskIndex < size; taskIndex++) {
                Cell<Double> copiedCell = costsWorkerTaskCellTable.get(workerIndex).get(taskIndex).copyCell();
                cellArrayList.add(copiedCell);
                allCells.add(copiedCell);
            }
        }


        Set<Cell<Double>> clonedStarredValueSet = new HashSet<>();
        for (Cell<Double> cell : starredCellSet) {
            clonedStarredValueSet.add(clonedCostWorkerTaskTable.get(cell.getRow()).get(cell.getColumn()));
        }

        Set<Cell<Double>> clonedPrimedValueSet = new HashSet<>();
        primedCellSet.forEach(cell -> clonedPrimedValueSet.add(clonedCostWorkerTaskTable.get(cell.getRow()).get(cell.getColumn())));
        return new CostMatrixWorkerGroupingMaps<>(
                this.workers,
                this.tasks,
                new HashSet<>(this.rowsCrossedSet),
                new HashSet<>(this.columnsCrossedSet),
                this.size,
                clonedPrimedValueSet,
                clonedStarredValueSet,
                clonedCostWorkerTaskTable,
                allCells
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
            double lowestValueChecked = Double.POSITIVE_INFINITY;
            if (normalisedAxis == Dimension.TASK) task = outer;
            else worker = outer;
            for (int inner = 0; inner < this.size; inner++) {
                if (normalisedAxis == Dimension.TASK) worker = inner;
                else task = inner;
                double nextCellValue = costsWorkerTaskCellTable.get(worker).get(task).getValue();
                lowestValueChecked = Math.min(lowestValueChecked, nextCellValue);
            }
            for (int inner = 0; inner < this.size; inner++) {
                if (normalisedAxis == Dimension.TASK) worker = inner;
                else task = inner;
                Cell<Double> cell = costsWorkerTaskCellTable.get(worker).get(task);
                cellsInCostOrder.remove(cell);
                Double value = cell.getValue();
                cell.setValue(value - lowestValueChecked);
                cellsInCostOrder.add(cell);
            }
        }

    }

    @Override
    public boolean applyMinimumCrossings() {
        uncrossAllRowsAndColumns();
        starSingleZeroColumns();

        if (starredCellSet.size() == size) {
            confirmStarredAssignments();
            return true;
        }

        boolean coveringAllZeros = true;
        Cell<Double> uncrossedZero = CELL_NOT_FOUND;
        while (coveringAllZeros) {
            crossStarredColumns();
            boolean columnSwappingLoop = true;
            while (columnSwappingLoop) {
                uncrossedZero = findUnCrossedZero();
                if (uncrossedZero.equals(CELL_NOT_FOUND)) {
                    columnSwappingLoop = false;
                    coveringAllZeros = false;
                } else
                    columnSwappingLoop = swapColumnForRow(uncrossedZero);
            }
            if (coveringAllZeros) {
                Deque<Cell<Double>> primeStarWalk = findPrimeStarWalk(uncrossedZero);
                permutationPrimesAndStars(primeStarWalk);
                uncrossAllRowsAndColumns();
                unPrimeAllValues();
            }
        }
        if (starredCellSet.size() == size) {
            confirmStarredAssignments();
            return true;
        }
        return false;
    }

    private void starSingleZeroColumns() {
        Map<Integer, Cell<Double>> columnToPotentialStarredCellMap = new HashMap<>();
        Set<Integer> columnsWithMoreThanOneZero = new HashSet<>();

        for (Cell<Double> doubleCell : cellsInCostOrder) {
            Double value = doubleCell.getValue();
            if (value > 0) break;
            if (value == 0) {
                int taskColumn = doubleCell.getColumn();

                if (columnsWithMoreThanOneZero.contains(taskColumn))
                    continue;

                if (columnToPotentialStarredCellMap.containsKey(taskColumn)) {
                    columnToPotentialStarredCellMap.remove(taskColumn);
                    columnsWithMoreThanOneZero.add(taskColumn);
                } else {
                    columnToPotentialStarredCellMap.put(taskColumn, doubleCell);
                }
            }
        }

        if (!columnToPotentialStarredCellMap.isEmpty()) {
            starredCellSet.addAll(columnToPotentialStarredCellMap.values());
        }

    }

    private int countStarredValues() {
        return starredCellSet.size();
    }

    private void confirmStarredAssignments() {
        for (Cell<Double> doubleCell : starredCellSet) {
            int workerRow = doubleCell.getRow();
            int taskColumn = doubleCell.getColumn();
            TaskRequest<T> tTaskRequest = tasks.get(taskColumn);
            if (tTaskRequest instanceof DoNothingTask<T>) continue;
            WorkerGrouping<T> tWorkerGrouping = workers.get(workerRow);
            assignedTasks.add(new Assignment<>(tTaskRequest, tWorkerGrouping));

        }
    }

    private void crossStarredColumns() {
        for (Cell<Double> doubleCell : starredCellSet) {
            columnsCrossedSet.add(doubleCell.getColumn());
        }
    }

    private Cell<Double> findUnCrossedZero() {
        for (Cell<Double> doubleCell : cellsInCostOrder) {
            Double value = doubleCell.getValue();
            if (value > 0) return CELL_NOT_FOUND;
            int workerRow = doubleCell.getRow();
            if (rowsCrossedSet.contains(workerRow)) continue;
            int taskColumn = doubleCell.getColumn();
            if (columnsCrossedSet.contains(taskColumn)) continue;
            primedCellSet.add(doubleCell);
            return doubleCell;
        }

        return CELL_NOT_FOUND;
    }

    private boolean swapColumnForRow(Cell<Double> primedZero) {
        int row = primedZero.getRow();
        int column = checkForStarInRow(row);
        if (column != NEGATIVE_SEARCH_RESULT) {
            columnsCrossedSet.remove(column);
            rowsCrossedSet.add(row);
            return true;
        } else return false;
    }

    private Deque<Cell<Double>> findPrimeStarWalk(Cell<Double> uncrossedZero) {
        Deque<Cell<Double>> walkList = new ArrayDeque<>();
        walkList.push(uncrossedZero);
        boolean continuingWalk = true;
        while (continuingWalk) {
            Cell<Double> primedZero = walkList.peek();
            if (primedZero == null)
                throw new IllegalArgumentException("Uncrossed zero cannot be null." + this);
            Cell<Double> nextStarredZero = findStarInColumn(primedZero);
            if (nextStarredZero.equals(CELL_NOT_FOUND)) continuingWalk = false;
            else {
                walkList.push(nextStarredZero);
                Cell<Double> nextPrimeZero = findPrimeInRow(nextStarredZero);
                walkList.push(nextPrimeZero);
            }
        }
        return walkList;
    }

    private void permutationPrimesAndStars(Deque<Cell<Double>> primeStarWalk) {
        boolean prime = true;
        while (!primeStarWalk.isEmpty()) {
            Cell<Double> nextValue = primeStarWalk.poll();
            if (prime) {
                primedCellSet.remove(nextValue);
                starredCellSet.add(nextValue);
                prime = false;
            } else {
                starredCellSet.remove(nextValue);
                prime = true;
            }
        }
    }

    private void unPrimeAllValues() {
        primedCellSet.clear();
    }

    private int checkForStarInRow(int row) {
        Optional<Cell<Double>> first = starredCellSet.stream().filter(cell -> cell.getRow() == row).findFirst();
        return first.map(Cell::getColumn).orElse(NEGATIVE_SEARCH_RESULT);
    }

    private Cell<Double> findStarInColumn(Cell<Double> primedColumnCell) {
        int columnIndex = primedColumnCell.getColumn();
        for (Cell<Double> doubleCell : starredCellSet) {
            if (doubleCell.getColumn() == columnIndex)
                return doubleCell;
        }
        return CELL_NOT_FOUND;
    }

    private Cell<Double> findPrimeInRow(Cell<Double> starredZero) {
        for (Cell<Double> doubleCell : primedCellSet) {
            if (doubleCell.getRow() == starredZero.getRow())
                return doubleCell;
        }
        return CELL_NOT_FOUND;
    }

    @Override
    public boolean modifyCostsByLowestUncrossedValue() {
        double lowestUncrossedValue = Double.POSITIVE_INFINITY;
        for (Cell<Double> doubleCell : cellsInCostOrder) {
            if (columnsCrossedSet.contains(doubleCell.getColumn()) || rowsCrossedSet.contains(doubleCell.getRow()))
                continue;
            else if (doubleCell.getValue().equals(Double.POSITIVE_INFINITY))
                break;
            else {
                lowestUncrossedValue = Math.min(lowestUncrossedValue, doubleCell.getValue());
                break;
            }
        }

        if (lowestUncrossedValue == Double.POSITIVE_INFINITY) return false;

        for (Cell<Double> doubleCell : cellsInCostOrder) {
            double doubleCellValue = doubleCell.getValue();
            if (doubleCellValue == Double.POSITIVE_INFINITY) continue;
            int crossingsCoefficient = -1;
            if (rowsCrossedSet.contains(doubleCell.getRow())) crossingsCoefficient += 1;
            if (columnsCrossedSet.contains(doubleCell.getColumn())) crossingsCoefficient += 1;
            double modifiedValue = doubleCellValue + (crossingsCoefficient * lowestUncrossedValue);
            doubleCell.setValue(modifiedValue);
        }

        return true;
    }

    @Override
    public Set<Assignment<T>> getAssignments() {
        return Collections.unmodifiableSet(assignedTasks);
    }

    @Override
    public void overrideAssignmentCost(Assignment<T> invalidAssignment, double cost) {
        Integer taskIndex = taskIndexMap.get(invalidAssignment.task());
        Integer workerIndex = workerIndexMap.get(invalidAssignment.workerGrouping());
        if (taskIndex == null || workerIndex == null)
            return;
        costsWorkerTaskCellTable.get(workerIndex).get(taskIndex).setValue(cost);
        if (cost == Double.POSITIVE_INFINITY)
            reComputeViability(workerIndex, taskIndex);
    }

    private void reComputeViability(Integer workerIndex, Integer taskIndex) {
        if (viableWorkerRows.contains(workerIndex)) {
            List<Cell<Double>> workerRowList = costsWorkerTaskCellTable.get(workerIndex);
            viableWorkerRows.remove(workerIndex);
            for (Cell<Double> doubleCell : workerRowList) {
                if (doubleCell.getValue() != Double.POSITIVE_INFINITY) {
                    viableWorkerRows.add(doubleCell.getRow());
                    break;
                }
            }
        }
        if (viableTaskColumns.contains(taskIndex)) {
            for (List<Cell<Double>> cells : costsWorkerTaskCellTable) {
                viableTaskColumns.remove(taskIndex);
                Cell<Double> doubleCell = cells.get(taskIndex);
                if (doubleCell.getValue() != Double.POSITIVE_INFINITY) {
                    viableTaskColumns.add(taskIndex);
                    break;
                }
            }
        }

    }

    @Override
    public double getSumOfAssignments() {
        if (assignedTasks.isEmpty()) return NO_ASSIGNMENT_MADE;
        double sum = 0.0;
        for (Assignment<T> assignedTask : assignedTasks) {
            double trueAssignmentCost = getTrueAssignmentCost(assignedTask);
            sum += trueAssignmentCost;
        }
        return sum;
    }

    private double getTrueAssignmentCost(Assignment<T> assignment) {

        double cost = assignment.task().getCost(assignment.workerGrouping());

        return cost;
    }

    enum Dimension {
        WORKER,
        TASK
    }
}
