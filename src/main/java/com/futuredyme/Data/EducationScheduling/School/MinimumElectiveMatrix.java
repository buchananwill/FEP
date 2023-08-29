package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Utils.CartesianProduct;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class MinimumElectiveMatrix {

    private static final int CORNER_CONSTANT = 1;
    private static final int AVOID_ARRAY_OUT_OF_BOUNDS = 1;
    private static final String INIT_VALUE = "INIT_VALUE";
    private final Set<String> electives;
    private final int electivesPerPerson;

    private final String[][] matrix;

    private final List<Set<String>> electivePreferences;

    /**The integer list is the rows to be combined, from left to right, to result in the given set.
     * */
    private Map<Set<String>, List<Integer>> matrixPlacementMap = new HashMap<>();

    private Map<String, List<int[]>> matrixLocationMap = new HashMap<>();

    /**
     * Inputs:
     * Set A - Set of all available electives
     * Integer k - Number of electives in each group
     * Set S - Set of all chosen elective groupings
     */
    public MinimumElectiveMatrix(Set<String> electives, int electivesPerPerson, List<Set<String>> electivePreferences) {
        this.electives = electives;
        this.electivesPerPerson = electivesPerPerson;
        this.electivePreferences = electivePreferences;
        this.matrix = initializeMatrix();

        populateElectiveMatrix(this.matrix);
    }

//1.  Initialisation
    private String[][] initializeMatrix() {
        int bandwidth = electives.size() - electivesPerPerson + CORNER_CONSTANT;

// 2. Initialize matrix M with dimensions bandwidth x pathLength
        String[][] electiveMatrix = new String[bandwidth][electivesPerPerson];
        for (String[] column : electiveMatrix
        ) {
            Arrays.fill(column, INIT_VALUE);
        }
        return electiveMatrix;
    }


    //3. Populate the matrix M
    private void populateElectiveMatrix(String[][] electiveMatrix) {
//      Count frequency of electives by frequency
        Map<String, AtomicInteger> itemCountMap = new HashMap<>();
        electivePreferences.forEach(set -> set.forEach(
                item -> itemCountMap.computeIfAbsent(item, k -> new AtomicInteger()).getAndIncrement()
        ));

        Queue<Map.Entry<String, AtomicInteger>> electiveQueueOnFrequency = createElectiveQueue(itemCountMap);

        fillMatrixFromQueue(electiveMatrix, electiveQueueOnFrequency);
//
//    4.  Perform a failsafe check
        Deque<String> electiveQueue = new ArrayDeque<>(electives);

//    Generate all combinations from A choose k
        Set<Set<String>> allCombinations = generateCombinatorialViaRecursion(electiveQueue);
//    Check if every combination exists in the matrix using Cartesian products


        mapCombinatorialsToMatrix(allCombinations);


    }






    private void fillMatrixFromQueue(String[][] electiveMatrix, Queue<Map.Entry<String, AtomicInteger>> electiveQueueOnFrequency) {
        // Polarity for filling. Negative is working row decreasing in index (i.e. ascending visually), column leftwards. Positive is the reverse.
        int fillDirection = -1;

        // Counters to synchronise the bi-polarity fill algorithm.
        int startRowCounter = 0;
        int startColumnCounter = 0;

        // Set limit on placements per entry to the short matrix dimension.
        int bandwidth = electiveMatrix.length;

        // Loop until all the Entry.keys are placed in the matrix.
        while (!electiveQueueOnFrequency.isEmpty()) {

            // Get the next entry set.
            Map.Entry<String, AtomicInteger> nextElective = electiveQueueOnFrequency.poll();

            // Set the starting row based on the polarity and counter state.
            int startRow;
            int startColumn;

            // Determine the starting column from whether we've reached the bottom/top of the matrix yet.
            if (startRowCounter < bandwidth) {
                startRow = fillDirection < 0 ? startRowCounter : bandwidth - startRowCounter - AVOID_ARRAY_OUT_OF_BOUNDS;
                startColumn = fillDirection < 0 ? 0 : electivesPerPerson - AVOID_ARRAY_OUT_OF_BOUNDS;
            } else {
                startRow = fillDirection < 0 ? startRowCounter - AVOID_ARRAY_OUT_OF_BOUNDS : 0;
                startColumn = fillDirection < 0 ? startColumnCounter: electivesPerPerson - startColumnCounter;
            }

            // Place the entry.key into the matrix until we hit a boundary condition or the entry limit.
            for (int rowCounter = startRow, columnCounter = startColumn;
                 rowCounter >= 0 && rowCounter < bandwidth &&
                         (rowCounter - startRow) * fillDirection < bandwidth &&
                         columnCounter >= 0 && columnCounter < electivesPerPerson &&
                         (columnCounter - startColumn) * -1*fillDirection < electivesPerPerson
                    ; rowCounter +=fillDirection, columnCounter -= fillDirection) {
                electiveMatrix[rowCounter][columnCounter] = nextElective.getKey();
                matrixLocationMap.computeIfAbsent(nextElective.getKey(), k -> new ArrayList<>()).add(new int[]{rowCounter, columnCounter});
            }

            // Reverse the polarity
            fillDirection *= -1;

            // If we're back to negative...
            if (fillDirection < 0) {
                // Increment the start row counter up to the bandwidth...
                if (startRow < bandwidth) startRowCounter++;
                // Then increment the start column counter instead
                else startColumnCounter++;
            }
        }
    }

    private Queue<Map.Entry<String, AtomicInteger>> createElectiveQueue(Map<String, AtomicInteger> stringAtomicIntegerMap) {

        // Create a priority queue with a custom comparator
        PriorityQueue<Map.Entry<String, AtomicInteger>> priorityQueue =
                new PriorityQueue<>((e1, e2) -> {
                    int cmp = Integer.compare(e1.getValue().get(), e2.getValue().get());
                    if (cmp == 0) {
                        return Integer.compare(e1.getKey().hashCode(), e2.getKey().hashCode());
                    }
                    return cmp;
                });

        stringAtomicIntegerMap.entrySet().forEach(priorityQueue::add);

        return priorityQueue;
    }

    private void mapCombinatorialsToMatrix(Set<Set<String>> allCombinations) {
        Deque<Set<String>> setDeque = new ArrayDeque<>(allCombinations);
        while (!setDeque.isEmpty()) {
            Set<String> nextSet = setDeque.poll();
            List<Integer> nextRowSequence = getRowSequence(nextSet);
            matrixPlacementMap.put(nextSet, nextRowSequence);
        }
    }

    @NotNull
    private List<Integer> getRowSequence(Set<String> nextSet) {
        List<Integer> nextRowList = new ArrayList<>();
        HashSet<String> setCopy = new HashSet<>(nextSet);
        for (int column = 0; column < nextSet.size(); column++) {
            for (int row = 0; row < matrix.length; row++) {
                String currentString = matrix[row][column];
                if (setCopy.contains(currentString)) {
                    nextRowList.add(row);
                    setCopy.remove(currentString);
                    break;
                }
            }
        }
        return nextRowList;
    }


    private void addMissingCombinations(Set<Set<String>> allCombinations) {
        System.out.println("Some combinations missing!");
        System.out.println(allCombinations.size());
    }

    private CartesianProduct<String> getStringCartesianProduct(String[][] electiveMatrix) {
        List<List<String>> matrixRows = new ArrayList<>();
        for (int row = 0; row < electivesPerPerson; row++) {
            List<String> matrixRow = new ArrayList<>();
            for (String[] matrix : electiveMatrix) {
                matrixRow.add(matrix[row]);
            }
            matrixRows.add(matrixRow);
        }

        return new CartesianProduct<>(matrixRows);
    }

    private Set<Set<String>> generateCombinatorialViaRecursion(Deque<String> electiveQueue) {
        Set<Set<String>> setOfCombinations = new HashSet<>();

        while (!electiveQueue.isEmpty()) {
            String principleElective = electiveQueue.poll();
            Deque<String> queueToRecurse = new ArrayDeque<>(electiveQueue);
            Set<String> partialCombination = new HashSet<>();
            partialCombination.add(principleElective);
            Set<Set<String>> sets = generateNextCombinationSubset(queueToRecurse, partialCombination, electivesPerPerson);
            setOfCombinations.addAll(sets);
        }
        return setOfCombinations;
    }

    private Set<Set<String>> generateNextCombinationSubset(Deque<String> recursedQueue, Set<String> partialCombination, int numberOfChoicesNeeded) {

        Set<Set<String>> setToReturn = new HashSet<>();
        Deque<String> queueToModify = new ArrayDeque<>(recursedQueue);

        if (numberOfChoicesNeeded - partialCombination.size() == 1) {
            while (!queueToModify.isEmpty()) {
                Set<String> nextSet = new HashSet<>(partialCombination);
                nextSet.add(queueToModify.poll());
                setToReturn.add(nextSet);
            }
        } else {
            while (!queueToModify.isEmpty()) {
                String nextElective = queueToModify.poll();
                Set<String> expandedPartialCombination = new HashSet<>(partialCombination);
                expandedPartialCombination.add(nextElective);
                setToReturn.addAll(generateNextCombinationSubset(queueToModify, expandedPartialCombination, numberOfChoicesNeeded));
            }
        }
        return setToReturn;
    }

    public List<Integer> getMatrixMapping(Set<String> setOfElectives) {
        return matrixPlacementMap.get(setOfElectives);
    }



/*
4. Assign matrix codes and count occurrences
    i. For each group g in S
    Assign the matrix code that corresponds to g
    Count occurrences of each matrix value

5. Release unused resources
    i. Identify matrix values that have not been used
    ii. Mark these values, indicating that the corresponding resources can be released


     */
}
