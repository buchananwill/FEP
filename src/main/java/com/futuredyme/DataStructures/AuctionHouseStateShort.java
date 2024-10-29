package com.futuredyme.DataStructures;

public class AuctionHouseStateShort {

    private final short[][] allocationMatrix;

    public AuctionHouseStateShort(short workerCount, short taskTypeCount) {
        allocationMatrix = new short[workerCount][];
        for (short i = 0; i < workerCount; i++) {
            allocationMatrix[i] = new short[taskTypeCount];
        }
    }

    public short incrementAndGet(final short workerIndex,final short taskIndex) {
        return ++allocationMatrix[workerIndex][taskIndex];
    }

    public short get(final short workerIndex, final short taskIndex) {
        return allocationMatrix[workerIndex][taskIndex];
    }

    public short decrementAndGet(final short workerIndex,final short taskIndex) {
        return --allocationMatrix[workerIndex][taskIndex];
    }



}
