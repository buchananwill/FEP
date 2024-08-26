package com.futuredyme.ServiceLayers.Utils;

import java.util.function.Function;
import java.util.function.Supplier;

public class FieldMapper<T,U,B> implements Function<T,B> {

    private final Function<T, U> fieldSupplier;

    private final Function<U, B> builderConsumer;

    public FieldMapper(Function<T, U> fieldSupplier, Function<U, B> builderConsumer) {
        this.fieldSupplier = fieldSupplier;
        this.builderConsumer = builderConsumer;
    }


    @Override
    public B apply(T t) {
        return fieldSupplier.andThen(builderConsumer).apply(t);
    }
}
