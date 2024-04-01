package com.futuredyme.Data.Generic.MetaData.Relationships;


import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;

import java.util.List;

/**
 * Should always include a unique constraint across the parent and child fields.<br>
 * If children may only be part of a single tree, the constraint on child and depth is also required. <br>
 * Must have a constructor that accepts parameters of parent and child, in order to use the ClosureManager
 * */
public interface Closure<N extends ClosureNode<N, C>, C extends Closure<N, C>> extends LongIdentifiable {

    N getChild();

    void setWeighting(Float weighting);

    void setChild(N child);

    Integer getDepth();

    Float getWeighting();

    void setDepth(Integer depth);

    N getParent();

    void setParent(N parent);


    List<N> getNodes();


}
