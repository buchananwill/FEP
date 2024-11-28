package com.futuredyme.Dto.ResourceFlowQueries;

import java.util.*;

public class ResourceFlowQueryArray implements ResourceFlowQueryInterface {

    private final int[] loadArray;
    private final List<Integer> nonZeroValues;
    private Integer hashCodeCache = null;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResourceFlowQueryArray that)) return false;
        for (Integer nonZeroValue : nonZeroValues) {
            if (loadArray[nonZeroValue] != that.loadArray[nonZeroValue]) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        if (hashCodeCache == null) {
            hashCodeCache = nonZeroValues.stream().map(i -> loadArray[i]).reduce(Objects::hash).orElse(0);
        }
        return hashCodeCache;
    }

    public ResourceFlowQueryArray(int[] loadArray) {
        this.loadArray = loadArray;
        nonZeroValues = new ArrayList<>();
        for (int i = 0; i < loadArray.length; i++) {
            if (loadArray[i] > 0) nonZeroValues.add(i);
        }
    }

    @Override
    public int getLoad(int index) {
        return loadArray[index];
    }

    public ResourceFlowQueryInterface mergeWith(ResourceFlowQueryInterface otherQuery) {
        Collection<Integer> workTaskTypeIndexCollection = otherQuery.getNonZeroWorkTaskTypeIndexCollection();
        int[] mergedArray = new int[Math.max(workTaskTypeIndexCollection.size(), loadArray.length)];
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
