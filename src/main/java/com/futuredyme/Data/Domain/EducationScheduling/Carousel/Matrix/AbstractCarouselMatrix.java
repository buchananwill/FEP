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


    }

    protected abstract Queue<CarouselElement<T>> getElectiveQueue();

    protected void fillMatrixFromQueue(Integer[][] electiveMatrix, Queue<CarouselElement<T>> electiveQueue) {
        // Polarity for filling. Negative is working row decreasing in index (i.e. ascending visually), column leftwards. Positive is the reverse.
        int fillDirection = getFillDirection(electiveQueue.peek(), electiveMatrix);

        // Counters to synchronise the bi-polarity fill algorithm.
        int startRowCounter = 0;
        int startColumnCounter = 0;

        // Set limit on placements per entry to the short matrix dimension.
        int bandwidth = electiveMatrix.length;

        // Loop until all the Entry.keys are placed in the matrix.
        while (!electiveQueue.isEmpty()) {

            // Get the next entry set.
            CarouselElement<T> nextElective = electiveQueue.poll();
            hashToElementMap.put(nextElective.hashCode(), nextElective);

            // Set the starting row based on the polarity and counter state.
            int startRow;
            int startColumn;

            // Determine the starting column from whether we've reached the bottom/top of the matrix yet.
            if (startRowCounter < bandwidth) {
                startRow = fillDirection < 0 ? startRowCounter : bandwidth - startRowCounter - AVOID_ARRAY_OUT_OF_BOUNDS;
                startColumn = fillDirection < 0 ? 0 : carouselColumns - AVOID_ARRAY_OUT_OF_BOUNDS;
            } else {
                startRow = fillDirection < 0 ? startRowCounter - AVOID_ARRAY_OUT_OF_BOUNDS : 0;
                startColumn = fillDirection < 0 ? startColumnCounter : carouselColumns - startColumnCounter;
            }

            // Place the entry.key into the matrix until we hit a boundary condition or the entry limit.
            for (int rowCounter = startRow, columnCounter = startColumn;
                 rowCounter >= 0 && rowCounter < bandwidth &&
                         (rowCounter - startRow) * fillDirection < bandwidth &&
                         columnCounter >= 0 && columnCounter < carouselColumns &&
                         (columnCounter - startColumn) * -1 * fillDirection < carouselColumns
                    ; rowCounter += fillDirection, columnCounter -= fillDirection) {
                electiveMatrix[rowCounter][columnCounter] = nextElective.hashCode();
                matrixLocationMap.computeIfAbsent(nextElective, k -> new ArrayList<>()).add(new int[]{rowCounter, columnCounter});
            }

            // Reverse the polarity
            fillDirection *= getFillDirection(electiveQueue.peek(), electiveMatrix);

            // If we're back to negative...
            if (fillDirection < 0) {
                // Increment the start row counter up to the bandwidth...
                if (startRow < bandwidth) startRowCounter++;
                    // Then increment the start column counter instead
                else startColumnCounter++;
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

//    @Override
//    public Map<Set<CarouselElement<T>>, List<CarouselElement<T>>> getCarouselSequenceMap() {
//
//        return Collections.unmodifiableMap(carouselSequenceMap);
//    }

    @Override
    public Map<Set<T>, List<T>> getElementSequenceMap() {

        return carouselSequenceMap.entrySet().stream().collect(Collectors.toMap(
                entry -> (entry.getKey().stream().map(CarouselElement::getMappedElement).collect(Collectors.toSet())),
                entry -> (entry.getValue().stream().map(CarouselElement::getMappedElement).toList())
        ));
    }
//
//    @Override
//    public List<Set<CarouselElement<T>>> getCarouselGroupings() {
//        int[][] counts = countUsageEachElement();
//        List<List<CarouselElement<T>>> carouselGroupings = getFullGroupingsList();
//
//        for (List<CarouselElement<T>> carouselGrouping : carouselGroupings) {
//            Set<CarouselElement<T>> elementsToRemove = new HashSet<>();
//            int indexOf = carouselGroupings.indexOf(carouselGrouping);
//            for (int elementIndex = 0; elementIndex < carouselGrouping.size(); elementIndex++) {
//                if (counts[elementIndex][indexOf]==0) elementsToRemove.add(carouselGrouping.get(elementIndex));
//            }
//            carouselGrouping.removeAll(elementsToRemove);
//        }
//        return carouselGroupings.stream().map(list -> list.stream().collect(Collectors.toSet())).toList();
//    }

    protected List<Set<CarouselElement<T>>> getElectivePreferences() {
        return electivePreferences;
    }
//
//    @Override
//    public int[][] countUsageEachElement(){
//        int[][] counts = new int[matrix.length][matrix[0].length];
//
//        for (Set<CarouselElement<T>> carouselElementSet : getElectivePreferences()) {
//            List<Integer> integers = matrixPlacementMap.get(carouselElementSet);
//            for (int column = 0; column < counts[0].length; column++) {
//                counts[integers.get(column)][column]++;
//            }
//        }
//
//        return counts;
//    }

    @Override
    public List<List<CarouselElement<T>>> getFullGroupingsList() {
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




    public class Factory {

        public static <T, M extends AbstractCarouselMatrix<T>> M getInstance(Class<M> clazz, Object... args) {
            try {
                // Find the appropriate constructor based on the provided arguments' types
                Class<?>[] argClasses = new Class<?>[args.length];
                for (int i = 0; i < args.length; i++) {
                    argClasses[i] = args[i].getClass();
                }

                // Get the constructor with parameter types matching the arguments
                Constructor<M> constructor = clazz.getConstructor(argClasses);

                // Create a new instance of the class with the provided arguments
                M newInstance = constructor.newInstance(args);
                newInstance.populateElectiveMatrix();
                return newInstance;

            } catch (Exception e) {
                // Handle exceptions such as NoSuchMethodException, IllegalAccessException,
                // InstantiationException, InvocationTargetException
                e.printStackTrace();
                return null;
            }
        }
    }

}
