package com.futuredyme.Data.Domain.EducationScheduling.Carousel.Matrix;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class CarouselMatrixAlternatingPattern<T> extends AbstractCarouselMatrix<T> {

    /**
     * Inputs:
     * Set A - Set of all available electives
     * Integer k - Number of electives in each group
     * Set S - Set of all chosen elective groupings
     */
    public CarouselMatrixAlternatingPattern(Set<CarouselElement<T>> electives, int numberOfCarousels, List<? extends Set<CarouselElement<T>>> electivePreferences) {
        super(electives, numberOfCarousels, electivePreferences);



    }

    @Override
    protected Queue<CarouselElement<T>> getElectiveQueue() {

        Map<CarouselElement<T>, AtomicInteger> elementAtomicIntegerMap = getItemCountMap();

        // Create a treeset with a custom comparator
        Set<CarouselElement<T>> queueTreeSet =
                new TreeSet<>((e1, e2) -> {
                    int cmp = Integer.compare(elementAtomicIntegerMap.get(e1).get(), elementAtomicIntegerMap.get(e2).get());
                    if (cmp == 0) {
                        return Integer.compare(e1.hashCode(), e2.hashCode());
                    }
                    return cmp;
                });

        queueTreeSet.addAll(elementAtomicIntegerMap.keySet());

        return new ArrayDeque<>(queueTreeSet);
    }


    @Override
    protected int getFillDirection(CarouselElement<T> peek, Integer[][] electiveMatrix) {
        int firstColumnNulls = 0;
        int lastColumnNulls = 0;

        for (Integer[] integers : electiveMatrix) {
            Integer firstColumnHash = integers[0];
            Integer lastColumnHash = integers[integers.length - 1];
            if (firstColumnHash == null) {
                firstColumnNulls++;
            }
            if (lastColumnHash == null) {
                lastColumnNulls++;
            }

        }

        int firstAsDefault = firstColumnNulls - lastColumnNulls;

        return firstAsDefault != 0 ? firstAsDefault : -1;

    }


}
