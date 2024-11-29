package com.futuredyme.Dto.ResourceFlowQueries;

import java.util.*;

public class ResourceFlowQueryArray implements ResourceFlowQueryInterface {

    private final int[] loadArray;
    private final List<Integer> nonZeroValues;
    private Integer hashCodeCache = null;
    private final BitSet nonZeroValueBitset;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResourceFlowQueryArray that)) return false;
        for (Integer nonZeroValue : nonZeroValues) {
            if (nonZeroValue >= that.loadArray.length) return false;
            if (loadArray[nonZeroValue] != that.loadArray[nonZeroValue]) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        if (hashCodeCache == null) {
            int result = nonZeroValueBitset.hashCode();
            for (Integer index : nonZeroValues) {
                result = 31 * result + loadArray[index];
            }
            hashCodeCache = result;
        }
        return hashCodeCache;
    }


    public ResourceFlowQueryArray(int[] loadArray) {
        this.loadArray = loadArray;
        nonZeroValues = new ArrayList<>();
        nonZeroValueBitset = new BitSet(loadArray.length);
        for (int i = 0; i < loadArray.length; i++) {
            if (loadArray[i] > 0) {
                nonZeroValues.add(i);
                nonZeroValueBitset.flip(i);
            }
        }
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
        for (Integer nonZeroIndex : nonZeroValues) {
            mergedArray[nonZeroIndex] += loadArray[nonZeroIndex];
        }
        for (Integer nonZeroIndex : workTaskTypeIndexCollection) {
            mergedArray[nonZeroIndex] += otherQuery.getLoad(nonZeroIndex);
        }
        return new ResourceFlowQueryArray(mergedArray);
    }

    @Override
    public Collection<Integer> getNonZeroWorkTaskTypeIndexCollection() {
        return nonZeroValues;
    }
}
