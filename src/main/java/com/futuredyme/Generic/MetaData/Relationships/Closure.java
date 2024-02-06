package com.futuredyme.Generic.MetaData.Relationships;


import java.util.List;

public interface Closure<T extends ClosureNode<T, C>, C extends Closure<T, C>> {
    T getChild();

    void setChild(T assetChild);

    Integer getDepth();

    void setDepth(Integer depth);

    T getParent();

    void setParent(T assetParent);

    Long getId();

    void setId(Long id);

    List<T> getNodes();
}
