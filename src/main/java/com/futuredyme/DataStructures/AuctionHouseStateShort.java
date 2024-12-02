package com.futuredyme.DataStructures;

import java.util.Objects;

public class AuctionHouseStateShort {

    private final short[][] allocationMatrix;
    private final short workerCount;
    private final short taskTypeCount;
    private AuctionHouseStateChunked stateChunked = null;

    public AuctionHouseStateShort(short workerCount, short taskTypeCount) {
        allocationMatrix = new short[workerCount][];
        this.workerCount = workerCount;
        this.taskTypeCount = taskTypeCount;
        for (short i = 0; i < workerCount; i++) {
            allocationMatrix[i] = new short[taskTypeCount];
        }
    }

    public static boolean indexExceedsShortRange(long index) {
        return index > 0xFFFF;
    }

    public short incrementAndGet(final short workerIndex,final short taskIndex) {
        clearCache();
        return ++allocationMatrix[workerIndex][taskIndex];
    }

    public short get(final short workerIndex, final short taskIndex) {
        return allocationMatrix[workerIndex][taskIndex];
    }

    public short decrementAndGet(final short workerIndex,final short taskIndex) {
        clearCache();
        return --allocationMatrix[workerIndex][taskIndex];
    }

    private void clearCache() {
        stateChunked = null;
    }

    /**
     * Lazily initializes the local cached of this state and returns it.
     * */
    public AuctionHouseStateChunked getChunkedCache() {
        if (stateChunked == null) {
            stateChunked = new AuctionHouseStateChunked(workerCount, taskTypeCount, allocationMatrix);
        }
        return stateChunked;
    }

    /**
     * Provides an explicit means to check equality of a volatile state against a given chunked, immutable one.
     * */
    public boolean isEqualToCachedState(AuctionHouseStateChunked stateChunked) {
        AuctionHouseStateChunked chunkedCache = getChunkedCache();
        return chunkedCache.equals(stateChunked);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AuctionHouseStateShort that)) return false;
        return Objects.equals(getChunkedCache(), that.getChunkedCache());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getChunkedCache());
    }
}
