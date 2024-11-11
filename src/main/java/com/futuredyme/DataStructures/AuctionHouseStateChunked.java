package com.futuredyme.DataStructures;

import org.jetbrains.annotations.NotNull;

public class AuctionHouseStateChunked {
    private final long[][] chunkedAllocationMatrix;
    private final int chunkCount;
    private final short workerCount;
    private final short taskTypeCount;
    private Integer cachedHashCode = null;


    public AuctionHouseStateChunked(short workerCount, short taskTypeCount, short[][] sourceArray) {
        this.workerCount = workerCount;
        this.taskTypeCount = taskTypeCount;
        this.chunkCount = (taskTypeCount + 3) / 4; // Calculate number of 4-short chunks
        this.chunkedAllocationMatrix = new long[workerCount][chunkCount];

        // Initialize each worker's allocation as an array of longs
        for (short i = 0; i < workerCount; i++) {
            chunkedAllocationMatrix[i] = new long[chunkCount];
        }

        fillFromArray(sourceArray);
    }

    private void fillFromArray(short[] @NotNull [] sourceArray) {
        if (sourceArray.length != workerCount) throw new IllegalArgumentException("Source array does not match worker count");
        for (int workerIndex = 0; workerIndex < sourceArray.length; workerIndex++) {
            short[] taskTypeCounts = sourceArray[workerIndex];
            if (taskTypeCounts.length != taskTypeCount) throw new IllegalArgumentException("Source array contained non-matching task type count");
            for (int taskTypeIndex = 0; taskTypeIndex < taskTypeCounts.length; taskTypeIndex++) {
                short typeCount = taskTypeCounts[taskTypeIndex];
                setAllocation((short) workerIndex, (short) taskTypeIndex, typeCount);
            }
        }
    }

    private void setAllocation(short workerIndex, short taskIndex, short value) {
        // Set allocation at the specified worker and task index
        int chunkIndex = getChunkIndex(taskIndex);
        int offset = getOffsetWithinChunk(taskIndex);
        mergeAnd(workerIndex, chunkIndex, getZeroMask(offset));
        mergeOr(workerIndex, chunkIndex, offsetIntoChunk(value, offset));
    }

    private static int getChunkIndex(short taskIndex) {
        return taskIndex / 4;
    }

    private static short getOffsetWithinChunk(short taskIndex) {
        return (short) ((3 - (taskIndex % 4)) * 16);
    }

    private void mergeAnd(short workerIndex, int chunkIndex, long chunk) {
        chunkedAllocationMatrix[workerIndex][chunkIndex] &= chunk; // Clear existing bits
    }

    private static long getZeroMask(int offset) {
        return ~offsetIntoChunk(0xFFFFL, offset);
    }

    private void mergeOr(short workerIndex, int chunkIndex, long chunk) {
        chunkedAllocationMatrix[workerIndex][chunkIndex] |= chunk; // Set new value
    }

    private static long offsetIntoChunk(long value, int offset) {
        return value << offset;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj instanceof AuctionHouseStateChunked otherChunkedState) {
            if (this.cachedHashCode != null && otherChunkedState.cachedHashCode != null && (!this.cachedHashCode.equals(otherChunkedState.cachedHashCode))) return false;
            if (otherChunkedState.workerCount != this.workerCount || otherChunkedState.taskTypeCount != this.taskTypeCount) return false;
            for (int workerIndex = 0; workerIndex < workerCount; workerIndex++) {
                for (int taskChunkIndex = 0; taskChunkIndex < chunkCount; taskChunkIndex++) {
                    long xorMerge = chunkedAllocationMatrix[workerIndex][taskChunkIndex] ^ otherChunkedState.chunkedAllocationMatrix[workerIndex][taskChunkIndex];
                    if ( xorMerge != 0) return false;
                }
            }
            return true;
        }
        return false;
    };

    @Override
    public int hashCode() {
        if (cachedHashCode != null) {
            return cachedHashCode;
        }
        int result = 1;
        result = 31 * result + workerCount;
        result = 31 * result + taskTypeCount;

        // Hash the contents of chunkedAllocationMatrix
        for (int i = 0; i < workerCount; i++) {
            for (int j = 0; j < chunkCount; j++) {
                result = 31 * result + Long.hashCode(chunkedAllocationMatrix[i][j]);
            }
        }

        cachedHashCode = result;

        return result;
    }

}
