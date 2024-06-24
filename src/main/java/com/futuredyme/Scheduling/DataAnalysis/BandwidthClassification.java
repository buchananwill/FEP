package com.futuredyme.Scheduling.DataAnalysis;

import java.util.Set;

public interface BandwidthClassification<T, U, V> {
    Set<T> getSetOfT();

    V getClassificationReference();

    Set<U> getSetOfU();

    int getBandwidthOfU();
}
