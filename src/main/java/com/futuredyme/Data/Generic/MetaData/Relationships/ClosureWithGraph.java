package com.futuredyme.Data.Generic.MetaData.Relationships;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ClosureWithGraph<N extends ClosureNodeWithGraph<N, C, G>, C extends ClosureWithGraph<N, C, G>, G extends ClosureGraph<N, C, G>> extends Closure<N, C>{

    @NotNull
    ClosureGraph<N, C, G> getGraph();

}
