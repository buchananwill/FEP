package com.futuredyme.Data.HungarianAuction.Elements;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Token of integer size to denote the means to enter an allocation auction.
 */
public final class EntryToken<T> {
    private final int size;

    private static final AtomicInteger tokenCounter = new AtomicInteger();

    private final int id;

    private boolean auctionIsLive = false;

    /** With serial numbers - a traceable audit trail for the allocation process.
     *
     */
    public EntryToken(int size) {
        this.size = size;
        id = tokenCounter.getAndIncrement();
    }

    public int size() {
        return size;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (EntryToken) obj;
        return this.id == that.getId();
    }

    private int getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "EntryToken[" +
                "size=" + size +
                ", ID="+ id + ']';
    }

    public boolean isAuctionIsLive() {
        return auctionIsLive;
    }

    public void setAuctionIsLive(boolean auctionIsLive) {
        this.auctionIsLive = auctionIsLive;
    }
}
