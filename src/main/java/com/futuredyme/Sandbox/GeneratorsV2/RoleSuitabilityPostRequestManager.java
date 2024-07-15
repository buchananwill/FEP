package com.futuredyme.Sandbox.GeneratorsV2;

import java.util.function.Function;

public class RoleSuitabilityPostRequestManager<T, U> {

    private final Function<T, U> tuFunction;

    public RoleSuitabilityPostRequestManager(Function<T, U> tuFunction) {
        this.tuFunction = tuFunction;
    }

    public U mapTtoU(T t) {
        return tuFunction.apply(t);
    }
}
