package com.futuredyme.Generic.MetaData.Relationships;

import java.util.List;

public interface ClosureNode<T, C extends Closure<T>> {

    List<C> getClosuresAsParent();

    List<C> getClosuresAsChild();

    List<C> getCompleteHierarchy();

    C attachToClosure(T parent, int depth);


    void addClosureAsChild(C tClosure);
}
