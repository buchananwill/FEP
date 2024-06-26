package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Dto.DataSummaries.ClassificationDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.util.Set;
import java.util.function.Supplier;

public interface BandwidthClassification<T extends LongIdentifiable, U, V extends LongIdentifiable> {
    Set<T> getSetOfT();

    V getClassificationReference();

    Set<U> getSetOfU();

    int getBandwidthOfU();

    ClassificationDto convertToClassificationDto(Supplier<Long> idSupplier, String type, String classificationReference);
}
