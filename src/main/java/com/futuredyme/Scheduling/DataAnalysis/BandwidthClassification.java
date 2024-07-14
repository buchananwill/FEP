package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Dto.DataSummaries.ClassificationDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;

import java.util.Set;
import java.util.function.Supplier;

public interface BandwidthClassification<T extends LongIdentifiable, U, V> {
    Set<T> getSetOfT();

    V getClassificationReference();

    Set<U> getSetOfU();

    int getBandwidthOfU();

    ClassificationDto convertToClassificationDto(Supplier<Long> idSupplier, String type, String classificationReference);

}
