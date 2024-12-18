package com.futuredyme.Algorithms.Sorting;

import java.util.Comparator;

public class WeightedComparator<T> {
    private final Comparator<T> comparator;
    private final float weight;

    public WeightedComparator(Comparator<T> comparator, float weight) {
        this.comparator = comparator;
        this.weight = weight;
    }

    public float compare(T o1, T o2) {
        int comparison = comparator.compare(o1, o2);
        return weight * comparison;
    }
}
