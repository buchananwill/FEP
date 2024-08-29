package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public interface Classification<T extends LongIdentifiable, U, V> {

    @NotNull
    Set<T> getSetOfT();

    @NotNull
    V getClassificationReference();

    @NotNull
    Set<U> getSetOfU();

    @NotNull
    int getBandwidthOfU();

}
