package com.futuredyme.Sandbox.GeneratorsV2;

import java.util.List;
import java.util.function.Supplier;

public class RandomFromList<T> implements Supplier<T> {

    private final List<T> sourceList;

    private final int listSize;

    public RandomFromList(List<T> sourceList) {
        this.sourceList = List.copyOf(sourceList);
        listSize = sourceList.size();
    }

    @Override
    public T get() {
        int index = (int) Math.floor(Math.random() * listSize);
        return sourceList.get(index);
    }
}
