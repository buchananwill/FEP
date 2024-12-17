package com.futuredyme.Dto.ResourceFlowQueries;

import java.util.BitSet;
import java.util.stream.IntStream;

public class ResourceFlowQueryArray implements ResourceFlowQueryInterface {

    private final int[] loadArray;
    private volatile Integer hashCodeCache = null;
    private final BitSet nonZeroValueBitset;

    public ResourceFlowQueryArray(int[] loadArray, IntStream nonZeroIndices) {
        this.loadArray = loadArray;
        nonZeroValueBitset = new BitSet(loadArray.length);
        nonZeroIndices.forEach(nonZeroValueBitset::set);
    }

    @Override
    public int hashCode() {
        if (hashCodeCache == null) {
            int result = nonZeroValueBitset.hashCode();
            for (int i = nonZeroValueBitset.nextSetBit(0); i >= 0; i = nonZeroValueBitset.nextSetBit(i + 1)) {
                // operate on index i here
                result = (result << 5) - result + loadArray[i]; // Use bit shifting (x * 31 == (x << 5) - x)
                if (i == Integer.MAX_VALUE) {
                    break; // or (i+1) would overflow
                }
            }
            hashCodeCache = result;
        }
        return hashCodeCache;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResourceFlowQueryArray that)) return false;
        if (bitsetsAreNotEqual(that)) return false;
        for (int i = nonZeroValueBitset.nextSetBit(0); i >= 0; i = nonZeroValueBitset.nextSetBit(i + 1)) {
            // operate on index i here
            if (loadArray[i] != that.loadArray[i]) return false;
            if (i == Integer.MAX_VALUE) {
                break; // or (i+1) would overflow
            }
        }
        return true;
    }

    private boolean bitsetsAreNotEqual(ResourceFlowQueryArray that) {
        return !nonZeroValueBitset.equals(that.nonZeroValueBitset);
    }

    @Override
    public int getLoad(int index) {
        if (index > loadArray.length) return 0;
        return loadArray[index];
    }

    @Override
    public int getSize() {
        return loadArray.length;
    }

    public ResourceFlowQueryArray mergeWith(ResourceFlowQueryInterface otherQuery) {
        IntStream indexStream = otherQuery.getNonZeroWorkTaskTypeIndexCollection();
        int otherSize = otherQuery.getSize();
        int arrayLength = Math.max(this.getSize(), otherSize);

        int[] mergedArray = new int[arrayLength];
        BitSet clone = (BitSet) nonZeroValueBitset.clone();
        nonZeroValueBitset.stream().forEach(i -> {
            mergedArray[i] += loadArray[i];
        });

        indexStream.forEach(nonZeroIndex -> {
            mergedArray[nonZeroIndex] += otherQuery.getLoad(nonZeroIndex);
            clone.set(nonZeroIndex);

        });
        return new ResourceFlowQueryArray(mergedArray, clone.stream());
    }

    @Override
    public IntStream getNonZeroWorkTaskTypeIndexCollection() {
        return nonZeroValueBitset.stream();
    }
}
