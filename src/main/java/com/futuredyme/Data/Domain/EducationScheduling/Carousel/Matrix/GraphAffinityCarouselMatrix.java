package com.futuredyme.Data.Domain.EducationScheduling.Carousel.Matrix;

import com.futuredyme.Algorithms.HungarianAuction.Combinatorials.IterativeNumericalCombinatorial;
import com.futuredyme.DataStructures.BiMap;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class GraphAffinityCarouselMatrix<T> extends AbstractCarouselMatrix<T> {

    /**
     * Inputs:
     * Set A - Set of all available electives
     * Integer k - Number of electives in each group
     * Set S - Set of all chosen elective groupings
     */

    private final Map<CarouselElement<T>, Integer> elementSplitPointMap;
    private Map<CarouselElement<T>, Set<CarouselElement<T>>> connectionDiversityMap = new HashMap<>();

    private int fillDirection = 0;

    public GraphAffinityCarouselMatrix(Set<CarouselElement<T>> electives, int numberOfCarousels, List<? extends Set<CarouselElement<T>>> electivePreferences, Map<CarouselElement<T>, Integer> elementSplitPointMap) {
        super(electives, numberOfCarousels, electivePreferences);
        this.elementSplitPointMap = elementSplitPointMap;
    }


    @Override
    protected Queue<CarouselElement<T>> getElectiveQueue() {

        Map<CarouselElement<T>, AtomicInteger> elementAtomicIntegerMap = getItemCountMap();

        Map<CarouselElement<T>, Set<CarouselElement<T>>> connectionDiversityMap = getConnectionDiversityMap();


        // Create a treeset with a custom comparator
        Set<CarouselElement<T>> queueTreeSet =
                new TreeSet<>((e1, e2) -> {

                    int elementFrequency1 = elementAtomicIntegerMap.get(e1).get();
                    int elementFrequency2 = elementAtomicIntegerMap.get(e2).get();

                    Integer splitPoint1 = elementSplitPointMap.get(e1);
                    Integer splitPoint2 = elementSplitPointMap.get(e2);

                    float split1 = (float) elementFrequency1 / splitPoint1;
                    float split2 = (float) elementFrequency2 / splitPoint2;

                    int splitComparison = Float.compare(split1, split2);
                    if (splitComparison != 0) return splitComparison;

                    int freqComparison = Integer.compare(elementFrequency1, elementFrequency2);
                    if (freqComparison != 0) return freqComparison;

                    int elementConnectionDiversityComparision = Integer.compare(connectionDiversityMap.get(e1).size(), connectionDiversityMap.get(e2).size());
                    if (elementConnectionDiversityComparision != 0) return elementConnectionDiversityComparision;

                    return Integer.compare(e1.hashCode(), e2.hashCode());
                });

        queueTreeSet.addAll(elementAtomicIntegerMap.keySet());

        return new ArrayDeque<>(queueTreeSet);
    }


    /**
     * For each element, builds the set of elements it appears within in an elective preference set at least one time.
     * */
    private Map<CarouselElement<T>, Set<CarouselElement<T>>> getConnectionDiversityMap() {
        if (connectionDiversityMap.isEmpty()) {
            List<Set<CarouselElement<T>>> electivePreferences = getElectivePreferences();
            Set<CarouselElement<T>> electives = getElectives();
            for (CarouselElement<T> rootElement : electives) {
                Set<CarouselElement<T>> connectionSet = new HashSet<>();
                for (CarouselElement<T> connectedElement : electives) {
                    if (connectedElement.equals(rootElement)) continue;
                    Set<CarouselElement<T>> elementPair = Set.of(rootElement, connectedElement);
                    for (Set<CarouselElement<T>> electivePreferenceSet : electivePreferences) {
                        if (electivePreferenceSet.containsAll(elementPair)) {
                            connectionSet.add(connectedElement);
                            break;
                        }
                        ;
                    }
                }
                connectionDiversityMap.put(rootElement, connectionSet);
            }
        }
        return connectionDiversityMap;
    }

    /**
     * Allows two fills in the same direction if it means that elements with no connections can share the same column.
     * */
    @Override
    protected int getFillDirection(CarouselElement<T> peek, Integer[][] electiveMatrix) {
        int differenceBetweenFillDirections = getDifferenceBetweenFillDirections();
        if (fillDirection == 0) {
            fillDirection = -1;
        } else if (Math.abs(differenceBetweenFillDirections) > 1) {
            fillDirection = differenceBetweenFillDirections < 0 ? -1 : 1;
        } else {
            int firstColumnConnections = 0;
            int lastColumnConnections = 0;
            Set<CarouselElement<T>> carouselElements = connectionDiversityMap.get(peek);
            Set<Integer> elementHashSet = carouselElements.stream().map(CarouselElement::hashCode).collect(Collectors.toSet());

            for (Integer[] integers : electiveMatrix) {
                Integer firstColumnHash = integers[0];
                Integer lastColumnHash = integers[integers.length - 1];
                if (firstColumnHash != null) {
                    if (elementHashSet.contains(firstColumnHash)) firstColumnConnections++;
                }
                if (lastColumnHash != null) {
                    if (elementHashSet.contains(lastColumnHash)) lastColumnConnections++;
                }

            }


            int connectionsComparison = firstColumnConnections - lastColumnConnections;
            if (connectionsComparison == 0) {
                fillDirection = fillDirection * fillDirection;
            }
            else if (connectionsComparison > 0 && fillDirection > 0) {
                fillDirection = 2;
            } else if (connectionsComparison > 0 && fillDirection < 0) {
                fillDirection = 1;
            } else if (connectionsComparison < 0 && fillDirection < 0) {
                fillDirection = -2;
            } else {
                fillDirection = -1;
            }

        }

        return fillDirection;
    }

    private int getDifferenceBetweenFillDirections() {
        return ((getStartRowLeftCounter() + getStartColumnLeftCounter()) - (getStartRowRightCounter() + getStartColumnRightCounter()));
    }


    public List<List<Integer>> getCoAppearanceCountMatrix() {
        List<List<Integer>> responseList = new ArrayList<>();
        BiMap<CarouselElement<T>, CarouselElement<T>, AtomicInteger> coAppearanceCountMap1 = getCoAppearanceCountMap();
        List<CarouselElement<T>> carouselElements = new ArrayList<>(getElectives());
        int[][] arrayArray = new int[carouselElements.size()][carouselElements.size()];
        for (int i = 0; i < carouselElements.size(); i++) {
            responseList.add(new ArrayList<>());
        }
        IterativeNumericalCombinatorial iterativeNumericalCombinatorial = new IterativeNumericalCombinatorial(carouselElements.size(), 2);
        while (iterativeNumericalCombinatorial.hasNext()) {
            int[] next = iterativeNumericalCombinatorial.getNext();
            int index1 = next[0];
            int index2 = next[1];
            CarouselElement<T> tCarouselElement1 = carouselElements.get(index1);
            CarouselElement<T> tCarouselElement2 = carouselElements.get(index2);
            Integer rowColumnValue = Optional.ofNullable(coAppearanceCountMap1.get(tCarouselElement1, tCarouselElement2)).map(AtomicInteger::get).orElse(0);
            arrayArray[index1][index2] = rowColumnValue;
            arrayArray[index2][index1] = rowColumnValue;
        }
        for (int i = 0; i < responseList.size(); i++) {
            List<Integer> integerList = responseList.get(i);
            for (int j = 0; j < responseList.size(); j++) {
                integerList.add(arrayArray[i][j]);
            }
        }
        return responseList;
    }
}
