package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.util.Set;

public interface Classification<T extends LongIdentifiable, U, V> {
    Set<T> getSetOfT();

    V getClassificationReference();

    Set<U> getSetOfU();

    int getBandwidthOfU();

}
