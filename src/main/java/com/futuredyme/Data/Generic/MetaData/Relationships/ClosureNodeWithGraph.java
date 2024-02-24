package com.futuredyme.Data.Generic.MetaData.Relationships;

import com.futuredyme.Data.Generic.Physical.Component.ComponentTypeGraph;

import java.util.List;
import java.util.Set;

public interface ClosureNodeWithGraph<N extends ClosureNodeWithGraph<N, C, G>, C extends ClosureWithGraph<N, C, G>, G extends ClosureGraph<N, C, G>> extends ClosureNode<N, C> {


    G getRootGraph();

    C attachToClosure(N parent, Integer depth, G graph);


    List<C> getClosuresAsChild(G graph);


    List<C> getAllClosures(G graph);


    List<C> getClosuresAsParent(G graph);


    Set<N> getAllNodes(G graph);

    void attachToParent(N parent, G graph);
}
