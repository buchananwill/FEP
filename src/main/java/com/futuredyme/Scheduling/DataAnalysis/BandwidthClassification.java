package com.futuredyme.Scheduling.DataAnalysis;

import java.util.Objects;
import java.util.Set;

/**
 * Groups together all the WorkTaskTypes that have exactly matching set of Parties/ProviderRoles suitable to perform the given ProviderRoleType
 * */
public class BandwidthClassification<T,U,V> {

    private final Set<T> tSet;
    private final V classificationReference;
    private final Set<U> uSet;

    public BandwidthClassification(Set<T> tTypeSet, Set<U> uTypeSet, V referenceTypeSet) {
        this.tSet = tTypeSet;
        this.classificationReference = referenceTypeSet;
        this.uSet = uTypeSet;
    }

    public Set<T> getTSet() {
        return tSet;
    }

    public V getClassificationReference() {
        return classificationReference;
    }

    @Override
    public int hashCode() {
        return Objects.hash(tSet, classificationReference);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BandwidthClassification<?,?, ?> that)) return false;
        return Objects.equals(tSet, that.tSet) && Objects.equals(classificationReference, that.classificationReference) && Objects.equals(uSet, that.uSet);
    }

    public Set<U> getUSet() {
        return Set.copyOf(uSet);
    }

}
