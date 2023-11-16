package com.futuredyme.Data.EducationScheduling.Carousel.Optimisation;

import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class LeanCarouselOptionMatrix<T> {

    private static final int CORNER_CONSTANT = 1;
    private static final int AVOID_ARRAY_OUT_OF_BOUNDS = 1;
    private final Set<CarouselElement<T>> electives;
    private final int electivesPerPerson;

    private final int[][] matrix;

    private final Map<Integer, CarouselElement<T>> hashToElementMap = new HashMap<>();

    private final List<Set<CarouselElement<T>>> electivePreferences;

    /**The integer list is the rows to be combined, from left to right, to result in the given set.
     * */
    private Map<Set<CarouselElement<T>>, List<Integer>> matrixPlacementMap = new HashMap<>();

    public Map<Set<CarouselElement<T>>, List<CarouselElement<T>>> getCarouselSequenceMap() {
        return Collections.unmodifiableMap(carouselSequenceMap);
    }

    public Map<Set<T>, List<T>> getElementSequenceMap() {
        return carouselSequenceMap.entrySet().stream().collect(Collectors.toMap(
                entry -> (entry.getKey().stream().map(CarouselElement::getMappedElement).collect(Collectors.toSet())),
                entry -> (entry.getValue().stream().map(CarouselElement::getMappedElement).toList())
        ));
    }

    private final Map<Set<CarouselElement<T>>, List<CarouselElement<T>>> carouselSequenceMap = new HashMap<>();

    private Map<CarouselElement<T>, List<int[]>> matrixLocationMap = new HashMap<>();

    /**
     * Inputs:
     * Set A - Set of all available electives
     * Integer k - Number of electives in each group
     * Set S - Set of all chosen elective groupings
     */
    public LeanCarouselOptionMatrix(Set<CarouselElement<T>> electives, int electivesPerPerson, List<Set<CarouselElement<T>>> electivePreferences) {
        this.electives = electives;
        this.electivesPerPerson = electivesPerPerson;
        this.electivePreferences = List.copyOf(electivePreferences);
        this.matrix = initializeMatrix();

        populateElectiveMatrix(this.matrix);
    }

//1.  Initialisation
    private int[][] initializeMatrix() {
        int bandwidth = electives.size() - electivesPerPerson + CORNER_CONSTANT;

// 2. Initialize matrix M with dimensions bandwidth x pathLength

        return new int[bandwidth][electivesPerPerson];
    }


    //3. Populate the matrix M
    private void populateElectiveMatrix(int[][] electiveMatrix) {
//      Count frequency of electives by frequency
        Map<CarouselElement<T>, AtomicInteger> itemCountMap = new HashMap<>();
        electivePreferences.forEach(set -> set.forEach(
                item -> itemCountMap.computeIfAbsent(item, k -> new AtomicInteger()).getAndIncrement()
        ));

        Queue<Map.Entry<CarouselElement<T>, AtomicInteger>> electiveQueueOnFrequency = createElectiveQueue(itemCountMap);

        fillMatrixFromQueue(electiveMatrix, electiveQueueOnFrequency);
//
//    4.  Perform a failsafe check
        Deque<CarouselElement<T>> electiveQueue = new ArrayDeque<>(electives);

//    Generate all combinations from A choose k
        Set<Set<CarouselElement<T>>> allCombinations = generateCombinatorialViaRecursion(electiveQueue);
//    Check if every combination exists in the matrix using Cartesian products

        Set<Set<CarouselElement<T>>> uniqueElectiveCombinationChoices = new HashSet<>(electivePreferences);

        mapUsedCombinationsMatrix(uniqueElectiveCombinationChoices);


    }






    private void fillMatrixFromQueue(int[][] electiveMatrix, Queue<Map.Entry<CarouselElement<T>, AtomicInteger>> electiveQueueOnFrequency) {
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
            Map.Entry<CarouselElement<T>, AtomicInteger> nextElective = electiveQueueOnFrequency.poll();
            hashToElementMap.put(nextElective.getKey().hashCode(), nextElective.getKey());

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
                electiveMatrix[rowCounter][columnCounter] = nextElective.getKey().hashCode();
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

    private Queue<Map.Entry<CarouselElement<T>, AtomicInteger>> createElectiveQueue(Map<CarouselElement<T>, AtomicInteger> elementAtomicIntegerMap) {

        // Create a treeset with a custom comparator
        Set<Map.Entry<CarouselElement<T>, AtomicInteger>> queueTreeSet =
                new TreeSet<>((e1, e2) -> {
                    int cmp = Integer.compare(e1.getValue().get(), e2.getValue().get());
                    if (cmp == 0) {
                        return Integer.compare(e1.getKey().hashCode(), e2.getKey().hashCode());
                    }
                    return cmp;
                });

        elementAtomicIntegerMap.entrySet().forEach(queueTreeSet::add);

        return new ArrayDeque<>(queueTreeSet);
    }

    private void mapUsedCombinationsMatrix(Set<Set<CarouselElement<T>>> allCombinations) {
        Deque<Set<CarouselElement<T>>> setDeque = new ArrayDeque<>(allCombinations);
        while (!setDeque.isEmpty()) {
            Set<CarouselElement<T>> nextSet = setDeque.poll();
            List<Integer> nextRowSequence = getRowSequence(nextSet);
            matrixPlacementMap.put(nextSet, nextRowSequence);
        }
    }

    @NotNull
    private List<Integer> getRowSequence(Set<CarouselElement<T>> nextSet) {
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

    private Set<Set<CarouselElement<T>>> generateCombinatorialViaRecursion(Deque<CarouselElement<T>> electiveQueue) {
        Set<Set<CarouselElement<T>>> setOfCombinations = new HashSet<>();

        while (!electiveQueue.isEmpty()) {
            CarouselElement<T> principleElective = electiveQueue.poll();
            Deque<CarouselElement<T>> queueToRecurse = new ArrayDeque<>(electiveQueue);
            Set<CarouselElement<T>> partialCombination = new HashSet<>();
            partialCombination.add(principleElective);
            Set<Set<CarouselElement<T>>> sets = generateNextCombinationSubset(queueToRecurse, partialCombination, electivesPerPerson);
            setOfCombinations.addAll(sets);
        }
        return setOfCombinations;
    }

    private Set<Set<CarouselElement<T>>> generateNextCombinationSubset(Deque<CarouselElement<T>> recursedQueue, Set<CarouselElement<T>> partialCombination, int numberOfChoicesNeeded) {

        Set<Set<CarouselElement<T>>> setToReturn = new HashSet<>();
        Deque<CarouselElement<T>> queueToModify = new ArrayDeque<>(recursedQueue);

        if (numberOfChoicesNeeded - partialCombination.size() == 1) {
            while (!queueToModify.isEmpty()) {
                Set<CarouselElement<T>> nextSet = new HashSet<>(partialCombination);
                nextSet.add(queueToModify.poll());
                setToReturn.add(nextSet);
            }
        } else {
            while (!queueToModify.isEmpty()) {
                CarouselElement<T> nextElective = queueToModify.poll();
                Set<CarouselElement<T>> expandedPartialCombination = new HashSet<>(partialCombination);
                expandedPartialCombination.add(nextElective);
                setToReturn.addAll(generateNextCombinationSubset(queueToModify, expandedPartialCombination, numberOfChoicesNeeded));
            }
        }
        return setToReturn;
    }

    public List<Set<CarouselElement<T>>> getCarouselGroupings() {
        int[][] counts = countUsageEachElement();
        List<List<CarouselElement<T>>> carouselGroupings = getFullGroupingsList();

        for (List<CarouselElement<T>> carouselGrouping : carouselGroupings) {
            Set<CarouselElement<T>> elementsToRemove = new HashSet<>();
            int indexOf = carouselGroupings.indexOf(carouselGrouping);
            for (int elementIndex = 0; elementIndex < carouselGrouping.size(); elementIndex++) {
                if (counts[elementIndex][indexOf]==0) elementsToRemove.add(carouselGrouping.get(elementIndex));
            }
            carouselGrouping.removeAll(elementsToRemove);
        }
        return carouselGroupings.stream().map(list -> list.stream().collect(Collectors.toSet())).toList();
    }
    public List<List<CarouselElement<T>>> getFullGroupingsList() {
        List<List<CarouselElement<T>>> listOfGroupings = new ArrayList<>();
        for (int column = 0; column < electivesPerPerson; column++) {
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

    public int[][] countUsageEachElement(){
        int[][] counts = new int[matrix.length][matrix[0].length];

        for (Set<CarouselElement<T>> carouselElementSet : electivePreferences) {
            List<Integer> integers = matrixPlacementMap.get(carouselElementSet);
            for (int column = 0; column < counts[0].length; column++) {
                counts[integers.get(column)][column]++;
            }
        }

        return counts;
    }
}
