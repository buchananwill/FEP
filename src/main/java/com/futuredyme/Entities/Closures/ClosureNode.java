package com.futuredyme.Entities.Closures;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.util.List;

/**
 * To maintain the pattern for this interface, defer these methods to the ClosureManager generic class:
 * <ol>
 *     <li>Get all closures</li>
 *     <li>Add closure</li>
 *     <li>Add parent</li>
 *     <li>Detach parent</li>
 *     <li>Get All Nodes</li>
 * </ol>
 *
 * */
public interface ClosureNode<N extends ClosureNode<N, C>, C extends Closure<N, C>> extends LongIdentifiable {

    List<C> getClosuresAsParent();
    List<C> getClosuresAsChild();

    ClosureManager<N,C> getClosureManager();


}
