package com.futuredyme.Data.HungarianAuction;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class Biddable<E> {
    private final E element;

    private final ConcurrentMap<TaskSource<E>, BidValue> bidMap = new ConcurrentHashMap<>();

    public Biddable(E element) {
        this.element = element;
    }

    public E getElement() {
        return element;
    }

    public double getValue(TaskSource<E> taskSource) {
        return bidMap.getOrDefault(taskSource, new BidValue()).getFinalValue();
    }



    public void modifyValueSum(TaskSource<E> taskSource, double increase) {
        bidMap.computeIfAbsent(taskSource, k -> new BidValue()).modifySum(increase);
    }

    public void modifyValueProduct(TaskSource<E> taskSource, double coefficient) {
        bidMap.computeIfAbsent(taskSource, k -> new BidValue()).modifyProduct(coefficient);
    }

    @Override
    public String toString() {
        return "PrioritizedElement{" +
                "element=" + element +
                ", bids=" + bidMap +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Biddable<?> that = (Biddable<?>) o;
        return getElement().equals(that.getElement());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getElement());
    }

    public void resetValueSum(TaskSource<E> eTaskSource) {
        bidMap.computeIfAbsent(eTaskSource, k -> new BidValue()).resetSum();
    }
    public void resetValueProduct(TaskSource<E> eTaskSource) {
        bidMap.computeIfAbsent(eTaskSource, k -> new BidValue()).resetProduct();
    }


}
