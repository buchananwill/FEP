package com.futuredyme.Data.Domain.EducationScheduling.Carousel.Matrix;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Constructor;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public abstract class AbstractCarouselMatrix<T> implements CarouselMatrix<T> {
    protected static final int CORNER_CONSTANT = 1;
    protected static final int AVOID_ARRAY_OUT_OF_BOUNDS = 1;
    protected final int carouselColumns;
    protected final Integer[][] matrix;
    protected final Map<Integer, CarouselElement<T>> hashToElementMap = new HashMap<>();
    protected final Map<Set<CarouselElement<T>>, List<CarouselElement<T>>> carouselSequenceMap = new HashMap<>();
    private final Set<CarouselElement<T>> electives;
    private final List<Set<CarouselElement<T>>> electivePreferences;
    /**
     * The integer list is the rows to be combined, from left to right, to result in the given set.
     */
    protected Map<Set<CarouselElement<T>>, List<Integer>> matrixPlacementMap = new HashMap<>();
    protected Map<CarouselElement<T>, List<int[]>> matrixLocationMap = new HashMap<>();

    boolean matrixIsPopulated = false;

    protected AbstractCarouselMatrix(Set<CarouselElement<T>> electives, int numberOfCarousels, List<? extends Set<CarouselElement<T>>> electivePreferences) {
        this.electives = electives;
        this.carouselColumns = numberOfCarousels;
        this.electivePreferences = List.copyOf(electivePreferences);
        this.matrix = initializeMatrix();
    }



    //1.  Initialisation
    protected Integer[][] initializeMatrix() {
            int bandwidth = electives.size() - carouselColumns + CORNER_CONSTANT;

    // 2. Initialize matrix M with dimensions bandwidth x pathLength

            return new Integer[bandwidth][carouselColumns];
        }

    protected Set<CarouselElement<T>> getElectives() {
        return electives;
    }

    @NotNull
    protected Map<CarouselElement<T>, AtomicInteger> getItemCountMap() {
        Map<CarouselElement<T>, AtomicInteger> itemCountMap = new HashMap<>();
        electivePreferences.forEach(set -> set.forEach(
                item -> itemCountMap.computeIfAbsent(item, k -> new AtomicInteger()).getAndIncrement()
        ));
        return itemCountMap;
    }

    //3. Populate the matrix M
    protected void populateElectiveMatrix() {
//      Count frequency of electives by frequency

        Queue<CarouselElement<T>> electiveQueue = getElectiveQueue();

        fillMatrixFromQueue(matrix, electiveQueue);

//    Check if every combination exists in the matrix using Cartesian products
        Set<Set<CarouselElement<T>>> uniqueElectiveCombinationChoices = new HashSet<>(electivePreferences);

        mapUsedCombinationsMatrix(uniqueElectiveCombinationChoices);

        matrixIsPopulated = true;
    }

    protected abstract Queue<CarouselElement<T>> getElectiveQueue();

    protected void fillMatrixFromQueue(Integer[][] electiveMatrix, Queue<CarouselElement<T>> electiveQueue) {
        // Polarity for filling. Negative is working row decreasing in index (i.e. ascending visually), column leftwards. Positive is the reverse.
//        int fillDirection = getFillDirection(electiveQueue.peek(), electiveMatrix);

        // Counters to synchronise the bi-polarity fill algorithm.
        int startRowLeftCounter = 0;
        int startRowRightCounter = 0;
        int startColumnLeftCounter = 0;
        int startColumnRightCounter = 0;



        // Set limit on placements per entry to the short matrix dimension.
        int totalRows = electiveMatrix.length;

        // Loop until all the Entry.keys are placed in the matrix.
        while (!electiveQueue.isEmpty()) {
            CarouselElement<T> nextElective = electiveQueue.poll();
            // Get the next entry set.
            hashToElementMap.put(nextElective.hashCode(), nextElective);

            int fillDirection = getFillDirection(nextElective, electiveMatrix);

            int startRowCounter = fillDirection < 0 ? startRowLeftCounter : startRowRightCounter;
            int startColumnCounter = fillDirection < 0 ? startColumnLeftCounter : startColumnRightCounter;

            // Set the starting row based on the polarity and counter state.
            int startRow = 0;
            int startColumn = 0;

            // Determine the starting column from whether we've reached the bottom/top of the matrix yet.
            if (fillDirection < 0) {
                startRow = fillDirection < 0 ? startRowCounter : totalRows - startRowCounter - AVOID_ARRAY_OUT_OF_BOUNDS;
            } else {
                startRow = fillDirection < 0 ? startRowCounter - AVOID_ARRAY_OUT_OF_BOUNDS : totalRows - startRowCounter;
            }
            if (startColumnCounter < carouselColumns) {
                startColumn = fillDirection < 0 ? 0 : carouselColumns - AVOID_ARRAY_OUT_OF_BOUNDS;
            } else {
                startColumn = fillDirection < 0 ? startColumnCounter : carouselColumns - startColumnCounter;
            }

            // Row must always be >= 0, < totalRows
            // Column must always be >= 0, < carouselColumns

            // Place the entry.key into the matrix until we hit a boundary condition or the entry limit.
            for (int rowCounter = startRow, columnCounter = startColumn;
                 rowCounter >= 0 && rowCounter < totalRows &&
//                         (rowCounter - startRow) * fillDirection < totalRows &&
                         columnCounter >= 0 && columnCounter < carouselColumns
//                         && (columnCounter - startColumn) * -1 * fillDirection < carouselColumns
                    ; rowCounter += fillDirection, columnCounter -= fillDirection) {
                electiveMatrix[rowCounter][columnCounter] = nextElective.hashCode();
                matrixLocationMap.computeIfAbsent(nextElective, k -> new ArrayList<>()).add(new int[]{rowCounter, columnCounter});
            }

            // Increment the counter for which fill we did.
            if (fillDirection < 0) {
                // Increment the start row counter up to the totalRows...
                if (startRow < totalRows) startRowLeftCounter++;
                    // Then increment the start column counter instead
                else startColumnLeftCounter++;
            } else {
                if (startColumn < carouselColumns ) startColumnRightCounter++;
                else startRowRightCounter++;
            }


        }
    }

    protected void mapUsedCombinationsMatrix(Set<Set<CarouselElement<T>>> allCombinations) {
        Deque<Set<CarouselElement<T>>> setDeque = new ArrayDeque<>(allCombinations);
        while (!setDeque.isEmpty()) {
            Set<CarouselElement<T>> nextSet = setDeque.poll();
            List<Integer> nextRowSequence = getRowSequence(nextSet);
            matrixPlacementMap.put(nextSet, nextRowSequence);
        }
    }

    protected abstract int getFillDirection(CarouselElement<T> peek, Integer[][] electiveMatrix);

    @NotNull
    protected List<Integer> getRowSequence(Set<CarouselElement<T>> nextSet) {
        List<Integer> nextRowList = new ArrayList<>();
        List<CarouselElement<T>> nextCarouselSequence = new ArrayList<>();
        HashSet<CarouselElement<T>> setCopy = new HashSet<>(nextSet);
        for (int column = 0; column < nextSet.size(); column++) {
            for (int row = 0; row < matrix.length; row++) {
                int hashcode = matrix[row][column];
                CarouselElement<T> currentElement = hashToElementMap.get(hashcode);
                if (setCopy.contains(currentElement)) {
                    nextRowList.add(row);
                    setCopy.remove(currentElement);
                    nextCarouselSequence.add(currentElement);
                    break;
                }
            }
        }
        carouselSequenceMap.put(nextSet, nextCarouselSequence);
        return nextRowList;
    }

    protected List<Set<CarouselElement<T>>> getElectivePreferences() {
        return electivePreferences;
    }

    @Override
    public final Map<Set<T>, List<T>> getElementSequenceMap() {
        if (!matrixIsPopulated) populateElectiveMatrix();
        return carouselSequenceMap.entrySet().stream().collect(Collectors.toMap(
                entry -> (entry.getKey().stream().map(CarouselElement::getMappedElement).collect(Collectors.toSet())),
                entry -> (entry.getValue().stream().map(CarouselElement::getMappedElement).toList())
        ));
    }

    @Override
    public final List<List<CarouselElement<T>>> getFullGroupingsList() {
        if (!matrixIsPopulated) populateElectiveMatrix();
        List<List<CarouselElement<T>>> listOfGroupings = new ArrayList<>();
        for (int column = 0; column < carouselColumns; column++) {
            List<CarouselElement<T>> nextSet = new ArrayList<>();
            for (int row = 0; row < matrix.length; row++) {
                int hashcode = matrix[row][column];
                CarouselElement<T> tCarouselElement = hashToElementMap.get(hashcode);
                nextSet.add(tCarouselElement);
            }
            listOfGroupings.add(nextSet);
        }
        return listOfGroupings;
    }





}
