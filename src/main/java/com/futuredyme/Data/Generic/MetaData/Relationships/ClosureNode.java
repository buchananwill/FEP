package com.futuredyme.Data.Generic.MetaData.Relationships;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;

import java.util.List;
import java.util.Set;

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
    /**
     * Returns all closures where this node is parent or child.
     * */
    List<C> getAllClosures();
    /**
     * Returns a new closure with the ClosureNode as child. No side effects.
     * */
    C attachToClosure(N parent, int depth);

    /**
     * Adds the closure to the List. Can be delegated internally to a {@link ClosureManager}
     * */
    void addClosure(C closure);

    /**
     * Attaches the node to the given parent. Can be delegated internally to a {@link ClosureManager}
     * */
    void attachToParent(N parent);

    /**
     * Detaches the node from its immediate parent. Can be delegated internally to a {@link ClosureManager}
     * */
    List<C> detachFromParents();


    /**
     * Returns every node from the tree(s) that this node belongs to.  Can be delegated internally to a {@link ClosureManager}
     * */
    Set<N> getAllNodes();


}
