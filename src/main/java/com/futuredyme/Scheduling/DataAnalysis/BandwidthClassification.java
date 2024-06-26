package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.util.Set;

public interface BandwidthClassification<T extends LongIdentifiable, U, V extends LongIdentifiable> {
    Set<T> getSetOfT();

    V getClassificationReference();

    Set<U> getSetOfU();

    int getBandwidthOfU();
}
