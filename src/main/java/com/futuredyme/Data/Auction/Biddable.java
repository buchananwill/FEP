package com.futuredyme.Data.Auction;

import com.futuredyme.Data.EducationScheduling.LessonCycle;
import com.futuredyme.Data.Scheduling.LessonTime;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class Biddable<E> {
    private final E element;

    private final ConcurrentMap<Buyer<E>, BidValue> bidMap = new ConcurrentHashMap<>();

    public Biddable(E element) {
        this.element = element;
    }

    public E getElement() {
        return element;
    }

    public double getValue(Buyer<E> buyer) {
        return bidMap.getOrDefault(buyer, new BidValue()).getFinalValue();
    }



    public void modifyValueSum(Buyer<E> buyer, double increase) {
        bidMap.computeIfAbsent(buyer, k -> new BidValue()).modifySum(increase);
    }

    public void modifyValueProduct(Buyer<E> buyer, double coefficient) {
        bidMap.computeIfAbsent(buyer, k -> new BidValue()).modifyProduct(coefficient);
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

    public void resetValueSum(Buyer<E> eBuyer) {
        bidMap.computeIfAbsent(eBuyer, k -> new BidValue()).resetSum();
    }
    public void resetValueProduct(Buyer<E> eBuyer) {
        bidMap.computeIfAbsent(eBuyer, k -> new BidValue()).resetProduct();
    }


}
