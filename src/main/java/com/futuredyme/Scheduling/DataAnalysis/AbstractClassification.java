package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Dto.DataSummaries.ClassificationDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Groups together all the instances of T that have exactly matching set of instances of U suitable to perform the given V. <br>
 * Equals and HashCode depend on ONLY the <strong>set of T elements</strong> classified as matching, and the <strong>classification reference</strong>.
 * */
public abstract class AbstractClassification<T extends LongIdentifiable,U,V> implements Classification<T, U, V> {

    private Integer cachedHashcode = null;

    @Override
    public int hashCode() {
        if (cachedHashcode == null) cachedHashcode = Objects.hash(getSetOfT(), getClassificationReference());
        return cachedHashcode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AbstractClassification<?,?, ?> that)) return false;
        return Objects.equals(getSetOfT(), that.getSetOfT()) && Objects.equals(getClassificationReference(), that.getClassificationReference());
    }


    @Override
    public int getBandwidthOfU() {
        return getSetOfU().size();
    }

    @Override
    public ClassificationDto convertToClassificationDto(Supplier<Long> idSupplier, String type, String classificationReference) {
        List<Long> memberIdList = getSetOfT().stream().map(T::getId).toList();
//        Long referenceTypeId = getClassificationReference(); TODO Revisit serializing classifications.
        return new ClassificationDto(
                hashCode(),
                idSupplier.get(),
                type,
                memberIdList,
                classificationReference,
                1L,
                getBandwidthOfU()
        );
    }


    @Override
    public String toString() {
        return "AbstractClassification{" +
                String.join(", ", getSetOfT().stream().map(T::toString).toList()) +
                '}';
    }
}
