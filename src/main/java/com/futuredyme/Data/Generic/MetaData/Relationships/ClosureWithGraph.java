package com.futuredyme.Data.Generic.MetaData.Relationships;

import com.futuredyme.Data.Generic.Physical.Product.ProductComponentGraph;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ClosureWithGraph<N extends ClosureNodeWithGraph<N, C, G>, C extends ClosureWithGraph<N, C, G>, G extends ClosureGraph<N, C, G>> extends Closure<N, C>{

    @NotNull
    G getGraph();

    void setGraph(G graph);
}
