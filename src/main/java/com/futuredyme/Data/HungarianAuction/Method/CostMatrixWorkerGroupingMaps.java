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

    private final Set<Cell<Double>> nonZeroValueCells = new HashSet<>();

    private final Set<Cell<Double>> zeroValueCells = new HashSet<>();

    private final Collection<Cell<Double>> finiteValueCells = new LinkedHashSet<>();

    private final Set<Cell<Double>> infinityValueCells = new HashSet<>();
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
//        if (cellsInCostOrder.size() != size*size)
//            throw new IllegalStateException("Missing cells in TreeSet " + this + this.cellsInCostOrder);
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
        for (Cell<Double> cell : allCells) {
            sortCellOnValue(cell);
        }
//        costsWorkerTaskCellTable.stream().flatMap(List::stream).forEach(cellsInCostOrder::add);
        this.workers = workers;
        mapWorkerIndices(workers);
        this.tasks = tasks;
        mapTaskIndices(tasks);


        this.rowsCrossedSet.addAll(rowsCrossedSet);
        this.columnsCrossedSet.addAll(columnsCrossedSet);
//        this.primedCellSet.addAll(primedValueSet);

        this.starredCellSet.addAll(starredValueSet);

        this.size = size;

    }

    private void sortCellOnValue(Cell<Double> cell) {
        Double cellValue = cell.getValue();
        if (cellValue == Double.POSITIVE_INFINITY) {
            this.infinityValueCells.add(cell);
            finiteValueCells.remove(cell);
        } else {
            finiteValueCells.add(cell);
        }
    }

    private void initToInfinityEveryCell() {
        for (int rowIndex = 0; rowIndex < size; rowIndex++) {
            List<Cell<Double>> costTaskList = new ArrayList<>(size);
            for (int columnIndex = 0; columnIndex < size; columnIndex++) {
                Cell<Double> doubleCell = new Cell<>(rowIndex, columnIndex, Double.POSITIVE_INFINITY);
                costTaskList.add(doubleCell);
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
            if (cost != Double.POSITIVE_INFINITY) {
                doubleCell.setValue(cost);
                finiteValueCells.add(doubleCell);
            } else {
                infinityValueCells.add(doubleCell);
            }
//            if (cost != Double.POSITIVE_INFINITY) {
//                viableWorkerRows.add(workerIndex);
//                viableTaskColumns.add(taskIndex);
//            }
        }
    }

    private Comparator<? super Cell<Double>> getCellValueComparatorIgnoresId() {
        Comparator<Cell<Double>> cellHashComparator = Comparator.comparingInt(Cell::hashCode);
        Comparator<Cell<Double>> valueComparator = Comparator.comparingDouble(Cell::getValue);
        Comparator<Cell<Double>> rowComparator = Comparator.comparingInt(Cell::getRow);
        Comparator<Cell<Double>> columnComparator = Comparator.comparingInt(Cell::getColumn);
        return valueComparator
                .thenComparing(rowComparator)
                .thenComparing(columnComparator)
                .thenComparing(cellHashComparator);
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
        normaliseRows();

        normaliseColumns();

    }

    private void normaliseRows() {

        for (int workerRow = 0; workerRow < this.size; workerRow++) {
            double lowestValueChecked = Double.POSITIVE_INFINITY;
            for (int taskColumn = 0; taskColumn < this.size; taskColumn++) {
                double nextCellValue = costsWorkerTaskCellTable.get(workerRow).get(taskColumn).getValue();
                lowestValueChecked = Math.min(lowestValueChecked, nextCellValue);
            }
            for (int taskColumn = 0; taskColumn < this.size; taskColumn++) {
                Cell<Double> cell = costsWorkerTaskCellTable.get(workerRow).get(taskColumn);
                Double value = cell.getValue();
                cell.setValue(value - lowestValueChecked);
                sortCellOnValue(cell);
            }
        }

    }

    private void normaliseColumns() {

        for (int taskColumn = 0; taskColumn < this.size; taskColumn++) {
            double lowestValueChecked = Double.POSITIVE_INFINITY;
            for (int workerRow = 0; workerRow < this.size; workerRow++) {
                double nextCellValue = costsWorkerTaskCellTable.get(workerRow).get(taskColumn).getValue();
                lowestValueChecked = Math.min(lowestValueChecked, nextCellValue);
            }
            for (int workerRow = 0; workerRow < this.size; workerRow++) {
                Cell<Double> cell = costsWorkerTaskCellTable.get(workerRow).get(taskColumn);
                Double value = cell.getValue();
                cell.setValue(value - lowestValueChecked);
                sortCellOnValue(cell);
            }
        }

    }

    @Override
    public boolean applyMinimumCrossings() {
        uncrossAllRowsAndColumns();
        primedCellSet.clear();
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
                    columnSwappingLoop = unCrossColumnAndCrossRow(uncrossedZero);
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


        for (Cell<Double> doubleCell : finiteValueCells) {
            Double value = doubleCell.getValue();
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
            for (Cell<Double> value : columnToPotentialStarredCellMap.values()) {
                int rowOfPotentialStarredCell = value.getRow();
                if (checkForStarInRow(rowOfPotentialStarredCell) == NEGATIVE_SEARCH_RESULT) {
                    starredCellSet.add(value);
                }
            }
        }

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
        for (Cell<Double> doubleCell : finiteValueCells) {
            Double value = doubleCell.getValue();
            if (value != 0)
                continue;
            int workerRow = doubleCell.getRow();
            if (rowsCrossedSet.contains(workerRow)) continue;
            int taskColumn = doubleCell.getColumn();
            if (columnsCrossedSet.contains(taskColumn)) continue;
            primedCellSet.add(doubleCell);
            return doubleCell;
        }

        return CELL_NOT_FOUND;
    }

    private boolean unCrossColumnAndCrossRow(Cell<Double> primedZero) {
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
        walkList.addFirst(uncrossedZero);
        boolean continuingWalk = true;
        while (continuingWalk) {
            Cell<Double> primedZero = walkList.getFirst();
            Cell<Double> nextStarredZero = findStarInColumn(primedZero);
            if (nextStarredZero.equals(CELL_NOT_FOUND)) continuingWalk = false;
            else {
                walkList.addFirst(nextStarredZero);
                Cell<Double> nextPrimeZero = findPrimeInRow(nextStarredZero);
                walkList.addFirst(nextPrimeZero);
            }
        }
        return walkList;
    }

    private void permutationPrimesAndStars(Deque<Cell<Double>> primeStarWalk) {
        boolean prime = true;
        while (!primeStarWalk.isEmpty()) {
            Cell<Double> nextValue = primeStarWalk.pollFirst();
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
        int rowOfStarredZero = starredZero.getRow();
        for (Cell<Double> doubleCell : primedCellSet) {
            if (doubleCell.getRow() == rowOfStarredZero)
                return doubleCell;
        }
        return CELL_NOT_FOUND;
    }

    @Override
    public boolean modifyCostsByLowestUncrossedValue() {
        double lowestUncrossedValue = Double.POSITIVE_INFINITY;
        for (Cell<Double> doubleCell : finiteValueCells) {
            if (!columnsCrossedSet.contains(doubleCell.getColumn()) && !rowsCrossedSet.contains(doubleCell.getRow())) {
                lowestUncrossedValue = Math.min(lowestUncrossedValue, doubleCell.getValue());
            }
        }
        if (lowestUncrossedValue == Double.NaN || lowestUncrossedValue == 0)
            return false;

        if (lowestUncrossedValue == Double.POSITIVE_INFINITY)
            return false;

        // TODO this could possible be more efficient by using set intersections instead of brute force iteration.

        double finalLowestUncrossedValue = lowestUncrossedValue;
        for (Cell<Double> doubleCell :finiteValueCells){
            modifyCell(doubleCell, finalLowestUncrossedValue);
        }

        return true;
    }

    private boolean modifyCell(Cell<Double> doubleCell, double finalLowestUncrossedValue) {
        double doubleCellValue = doubleCell.getValue();
        if (doubleCellValue == Double.POSITIVE_INFINITY) {
            throw new IllegalStateException("Why is there an infinity here?");
        }
        int crossingsCoefficient = -1;
        if (rowsCrossedSet.contains(doubleCell.getRow())) crossingsCoefficient += 1;
        if (columnsCrossedSet.contains(doubleCell.getColumn())) crossingsCoefficient += 1;
        if (crossingsCoefficient != 0) {
            double modifiedValue = doubleCellValue + (crossingsCoefficient * finalLowestUncrossedValue);
            doubleCell.setValue(modifiedValue);
            return true;
        }
        return false;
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
        Cell<Double> doubleCell = costsWorkerTaskCellTable.get(workerIndex).get(taskIndex);

        doubleCell.setValue(cost);
        sortCellOnValue(doubleCell);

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
