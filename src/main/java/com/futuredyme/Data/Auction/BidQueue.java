package com.futuredyme.Data.Auction;

import java.util.*;
import java.util.stream.Stream;

public class BidQueue<E> {

    public Buyer<E> getBuyer() {
        return buyer;
    }

    private final Buyer<E> buyer;
    private final TreeSet<Biddable<E>> queue;

    public void lose(Biddable<E> winningLot) {
        queue.remove(winningLot);
    }

    @Override
    public String toString() {
        return "BidQueue{" +
                "queue=" + queue +
                '}';
    }

    public Stream<Biddable<E>> streamElements() {
        return queue.stream();
    }

    public BidQueue(Buyer<E> buyer) {
        this.buyer = buyer;

        Comparator<Biddable<E>> biddableComparator = Comparator.<Biddable<E>, Double>comparing(b -> b.getValue(buyer))
                .thenComparing(Biddable::hashCode);

        this.queue = new TreeSet<>(biddableComparator);
    }

    public void offer(Biddable<E> e) {
            queue.add(e);
    }

    public Biddable<E> poll() {
        return queue.pollFirst();
    }

    public Double peek() {
        if (queue.first() != null) {
            return queue.first().getValue(buyer);
        } else return null;
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
