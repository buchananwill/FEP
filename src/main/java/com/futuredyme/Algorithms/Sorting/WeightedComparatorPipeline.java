package com.futuredyme.Algorithms.Sorting;

import java.util.Comparator;
import java.util.List;

public class WeightedComparatorPipeline<T> implements Comparator<T> {
    private final List<WeightedComparator<T>> weightedComparators;

    public WeightedComparatorPipeline(List<WeightedComparator<T>> weightedComparators) {
        this.weightedComparators = weightedComparators;
    }

    public int compare(T o1, T o2) {
        float totalScore = 0;
        for (WeightedComparator<T> wc : weightedComparators) {
            totalScore += wc.compare(o1, o2);
        }
        // Normalize or round the result to an integer for Comparator compatibility
        return Float.compare(totalScore, 0);
    }
}
