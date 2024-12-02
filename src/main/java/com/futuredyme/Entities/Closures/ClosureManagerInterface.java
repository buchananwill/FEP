package com.futuredyme.Entities.Closures;

import java.util.List;
import java.util.Set;

public interface ClosureManagerInterface<N extends ClosureNode<N, C>, C extends Closure<N,C>> {

    /**
     * Returns all closures where this node is parent or child.
     * */
    List<C> getAllClosures();
//    /**
//     * Returns a new closure with the ClosureNode as child. No side effects.
//     * */
//    C attachToClosure(N parent, int depth);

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

    Set<N> getChildren(int i);

    Set<N> getParents(int i);

    boolean isNonSelfAncestorOf(N n);
}
