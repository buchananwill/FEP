package com.futuredyme.ServiceLayers.Utils;

import java.util.List;
import java.util.function.Function;

public class SelectiveCloner<T, B> {

    private final T originalInstance;

    private final List<FieldMapper<T, ?, B>> fieldMapperList;

    private final Function<B, T> outputProducer;

    public SelectiveCloner(T originalInstance, List<FieldMapper<T, ?, B>> fieldMapperList, Function<B, T> outputProducer) {
        this.originalInstance = originalInstance;
        this.fieldMapperList = fieldMapperList;
        this.outputProducer = outputProducer;
    }

    public T produceSelectiveClone() {
        List<B> list = fieldMapperList.stream()
                .map(mapper -> mapper.apply(originalInstance))
                .toList();
        return outputProducer.apply(list.get(list.size()-1));
    }
}
