package com.futuredyme.Data.Auction;

import java.util.*;
import java.util.stream.Stream;

public class BidQueue<E> {

    private final Buyer<E> buyer;
    private final TreeSet<Biddable<E>> queue;
    private final int maxSize;

    public void lose(Biddable<E> winningLot) {
        queue.remove(winningLot);
    }

    @Override
    public String toString() {
        return "BidQueue{" +
                "queue=" + queue +
                ", maxSize=" + maxSize +
                '}';
    }

    public Stream<Biddable<E>> streamElements() {
        return queue.stream();
    }

    public BidQueue(int maxSize, Buyer<E> buyer) {
        this.maxSize = maxSize;
        this.buyer = buyer;

        Comparator<Biddable<E>> biddableComparator = Comparator.<Biddable<E>, Double>comparing(b -> b.getValue(buyer))
                .thenComparing(Biddable::hashCode);

        this.queue = new TreeSet<>(biddableComparator);
    }

    public void offer(Biddable<E> e) {
        if (queue.size() < maxSize) {
            queue.add(e);
        } else if (queue.comparator() != null && queue.comparator().compare(e, queue.last()) < 0) {
            // Only add the new element if it is smaller than the largest (last) element in the queue
            Biddable<E> lastBiddable = queue.last();
            queue.remove(lastBiddable);
            queue.add(e);
        }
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
