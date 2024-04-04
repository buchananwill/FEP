package com.futuredyme.Entities.Closures;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;

public interface FepGraph<N extends ClosureNode<N,C>,C extends Closure<N,C>> extends LongIdentifiable {

    N getRoot();

    N getRepresentativeNode();

    String getName();


}
