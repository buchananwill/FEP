package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.util.Objects;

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
    public String toString() {
        return "AbstractClassification{" +
                String.join(", ", getSetOfT().stream().map(T::toString).toList()) +
                '}';
    }
}
