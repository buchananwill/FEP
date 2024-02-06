package com.futuredyme.Generic.MetaData.Relationships;



public interface Closure<T> {
    T getChild();

    void setChild(T assetChild);

    Integer getDepth();

    void setDepth(Integer depth);

    T getParent();

    void setParent(T assetParent);

    Long getId();

    void setId(Long id);
}
