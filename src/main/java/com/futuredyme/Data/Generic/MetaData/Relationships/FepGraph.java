package com.futuredyme.Data.Generic.MetaData.Relationships;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;

public interface FepGraph<N extends ClosureNode<N,C>,C extends Closure<N,C>> extends LongIdentifiable {

    N getRoot();

    N getRepresentativeNode();

    String getName();


}
