package com.futuredyme.Scheduling.Carousel.Matrix;

import com.futuredyme.Algorithms.HungarianAuction.Combinatorials.IterativeNumericalCombinatorial;
import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public abstract class AbstractCarouselMatrix<T> implements CarouselMatrix<T> {
    protected static final int CORNER_CONSTANT = 1;
    protected static final int AVOID_ARRAY_OUT_OF_BOUNDS = 1;
    protected final int carouselColumns;
    protected final Integer[][] carouselPlacementMatrix;

    protected final BiMap<CarouselElement<T>, CarouselElement<T>, AtomicInteger> coAppearanceCountMap;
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

    protected int getStartRowLeftCounter() {
        return startRowLeftCounter;
    }

    protected int getStartRowRightCounter() {
        return startRowRightCounter;
    }

    protected int getStartColumnLeftCounter() {
        return startColumnLeftCounter;
    }

    protected int getStartColumnRightCounter() {
        return startColumnRightCounter;
    }

    private int startRowLeftCounter;
    private int startRowRightCounter;
    private int startColumnLeftCounter;
    private int startColumnRightCounter;

    protected AbstractCarouselMatrix(Set<CarouselElement<T>> electives, int numberOfCarousels, List<? extends Set<CarouselElement<T>>> electivePreferences) {
        this.electives = electives;
        this.carouselColumns = numberOfCarousels;
        this.electivePreferences = List.copyOf(electivePreferences);
        this.carouselPlacementMatrix = initializeMatrix();
        coAppearanceCountMap = new HashBiMap<>();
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

    /**
     * Counts how many times each CarouselElement occurs across all electivePreferences.
     * */
    @NotNull
    protected Map<CarouselElement<T>, AtomicInteger> getItemCountMap() {
        Map<CarouselElement<T>, AtomicInteger> itemCountMap = new HashMap<>();
        electivePreferences.forEach(set -> set.forEach(
                item -> itemCountMap.computeIfAbsent(item, k -> new AtomicInteger()).getAndIncrement()
        ));
        // If some electives weren't chosen, be sure to add them anyway with count = 0.
        // Otherwise, an incomplete matrix error will occur.
        electives.forEach(
                elective -> itemCountMap.computeIfAbsent(elective, k -> new AtomicInteger(0))
        );
        return itemCountMap;
    }

    //3. Populate the matrix M
    protected void populateElectiveMatrix() {
//      Count frequency of electives by frequency

        Queue<CarouselElement<T>> electiveQueue = getElectiveQueue();

        fillMatrixFromQueue(carouselPlacementMatrix, electiveQueue);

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
        startRowLeftCounter = 0;
        startRowRightCounter = 0;
        startColumnLeftCounter = 0;
        startColumnRightCounter = 0;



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
                startRow = startRowCounter;
                startColumn = startColumnCounter;
            } else {
                startRow = totalRows - AVOID_ARRAY_OUT_OF_BOUNDS - startRowCounter;
                startColumn = carouselColumns - AVOID_ARRAY_OUT_OF_BOUNDS - startColumnCounter;
            }

            // Row must always be >= 0, < totalRows
            // Column must always be >= 0, < carouselColumns

            // Place the entry.key into the matrix until we hit a boundary condition or the entry limit.
            for (int rowCounter = startRow, columnCounter = startColumn;
                 rowCounter >= 0
//                         && rowCounter < totalRows
//                         && columnCounter >= 0
                         && columnCounter < carouselColumns
                    ; rowCounter--, columnCounter++) {
                electiveMatrix[rowCounter][columnCounter] = nextElective.hashCode();
                matrixLocationMap.computeIfAbsent(nextElective, k -> new ArrayList<>()).add(new int[]{rowCounter, columnCounter});
            }

            // Increment the counter for which fill we did.
            if (fillDirection < 0) {
                // Increment the start row counter up to the totalRows...
                if (startRow < totalRows) {
                    startRowLeftCounter++;
                }
                    // Then increment the start column counter instead
                else {
                    startColumnLeftCounter++;
                }
            } else {
                if (startColumn > 0) {
                    startColumnRightCounter++;
                }
                else {
                    startRowRightCounter++;
                }
            }


        }

        // Sanity check:
        for (int i = 0; i < totalRows; i++) {
            for (int j = 0; j < carouselColumns; j++) {
                if (carouselPlacementMatrix[i][j] == null) {
                    throw new IllegalStateException("Incomplete matrix error!");
                }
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
            for (int row = 0; row < carouselPlacementMatrix.length; row++) {
                int hashcode = carouselPlacementMatrix[row][column];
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
            for (int row = 0; row < carouselPlacementMatrix.length; row++) {
                int hashcode = carouselPlacementMatrix[row][column];
                CarouselElement<T> tCarouselElement = hashToElementMap.get(hashcode);
                nextSet.add(tCarouselElement);
            }
            listOfGroupings.add(nextSet);
        }
        return listOfGroupings;
    }

    @Override
    public int getSize() {
        return carouselPlacementMatrix.length * carouselColumns;
    }

    public BiMap<CarouselElement<T>, CarouselElement<T>, AtomicInteger> getCoAppearanceCountMap() {
        if (coAppearanceCountMap.isReallyEmpty()) {
            for (Set<CarouselElement<T>> electivePreference : electivePreferences) {
                List<CarouselElement<T>> carouselElements = new ArrayList<>(electivePreference);
                IterativeNumericalCombinatorial iterativeNumericalCombinatorial = new IterativeNumericalCombinatorial(carouselElements.size(), 2);
                while (iterativeNumericalCombinatorial.hasNext()) {
                    int[] next = iterativeNumericalCombinatorial.getNext();
                    CarouselElement<T> tCarouselElement1 = carouselElements.get(next[0]);
                    CarouselElement<T> tCarouselElement2 = carouselElements.get(next[1]);
                    coAppearanceCountMap.computeIfAbsent(tCarouselElement1, tCarouselElement2, key -> new AtomicInteger(0)).incrementAndGet();
                    coAppearanceCountMap.computeIfAbsent(tCarouselElement2, tCarouselElement1, key -> new AtomicInteger(0)).incrementAndGet();
                }
            }
        }
        return coAppearanceCountMap;
    }





}
