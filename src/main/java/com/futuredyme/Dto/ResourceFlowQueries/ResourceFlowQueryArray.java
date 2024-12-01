package com.futuredyme.Dto.ResourceFlowQueries;

import java.util.BitSet;
import java.util.Collection;

public class ResourceFlowQueryArray implements ResourceFlowQueryInterface {

    private final int[] loadArray;
    private Integer hashCodeCache = null;
    private final BitSet nonZeroValueBitset;

    public ResourceFlowQueryArray(int[] loadArray) {
        this.loadArray = loadArray;
        nonZeroValueBitset = new BitSet(loadArray.length);

        for (int i = 0; i < loadArray.length; i++) {
            if (loadArray[i] > 0) {
                nonZeroValueBitset.flip(i);
            }
        }
    }

    @Override
    public int hashCode() {
        if (hashCodeCache == null) {
            int result = nonZeroValueBitset.hashCode();
            for (int i = nonZeroValueBitset.nextSetBit(0); i >= 0; i = nonZeroValueBitset.nextSetBit(i + 1)) {
                // operate on index i here
                result = 31 * result + loadArray[i];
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
        if (!nonZeroValueBitset.equals(that.nonZeroValueBitset)) return false;
        for (int i = nonZeroValueBitset.nextSetBit(0); i >= 0; i = nonZeroValueBitset.nextSetBit(i + 1)) {
            // operate on index i here
            if (loadArray[i] != that.loadArray[i]) return false;
            if (i == Integer.MAX_VALUE) {
                break; // or (i+1) would overflow
            }
        }
        return true;
    }

    @Override
    public int getLoad(int index) {
        if (index > loadArray.length) return 0;
        return loadArray[index];
    }

    public ResourceFlowQueryArray mergeWith(ResourceFlowQueryInterface otherQuery) {
        Collection<Integer> workTaskTypeIndexCollection = otherQuery.getNonZeroWorkTaskTypeIndexCollection();
        int arrayLength = loadArray.length;
        for (Integer i : workTaskTypeIndexCollection) {
            arrayLength = Math.max(arrayLength, i+1);
        }
        int[] mergedArray = new int[arrayLength];
        for (int i = nonZeroValueBitset.nextSetBit(0); i >= 0; i = nonZeroValueBitset.nextSetBit(i + 1)) {
            mergedArray[i] += loadArray[i];
            if (i == Integer.MAX_VALUE) {
                break; // or (i+1) would overflow
            }
        }
        for (Integer nonZeroIndex : workTaskTypeIndexCollection) {
            mergedArray[nonZeroIndex] += otherQuery.getLoad(nonZeroIndex);
        }
        return new ResourceFlowQueryArray(mergedArray);
    }

    @Override
    public Collection<Integer> getNonZeroWorkTaskTypeIndexCollection() {
        return nonZeroValueBitset.stream().boxed().toList();
    }
}
