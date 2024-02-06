package com.futuredyme.Generic.MetaData.Relationships;

import java.util.List;
import java.util.Set;

public interface ClosureNode<T, C extends Closure<T>> {

    List<C> getClosuresAsParent();
    List<C> getClosuresAsChild();
    List<C> getAllClosures();
    C attachToClosure(T parent, int depth);
    void addClosure(C tClosure);

    void addParent(T parent);

    Set<T> getAllNodes();


}
