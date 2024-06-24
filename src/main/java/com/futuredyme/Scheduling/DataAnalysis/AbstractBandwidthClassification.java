package com.futuredyme.Scheduling.DataAnalysis;

import java.util.Objects;

/**
 * Groups together all the instances of T that have exactly matching set of instances of U suitable to perform the given V
 * */
public abstract class AbstractBandwidthClassification<T,U,V> implements BandwidthClassification<T, U, V> {



    @Override
    public int hashCode() {
        return Objects.hash(getSetOfT(), getClassificationReference());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AbstractBandwidthClassification<?,?, ?> that)) return false;
        return Objects.equals(getSetOfT(), that.getSetOfT()) && Objects.equals(getClassificationReference(), that.getClassificationReference());
    }



    @Override
    public int getBandwidthOfU() {
        return getSetOfU().size();
    }

}
