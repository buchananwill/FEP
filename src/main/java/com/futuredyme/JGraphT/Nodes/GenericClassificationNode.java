package com.futuredyme.JGraphT.Nodes;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.DataAnalysis.Classification;

public class GenericClassificationNode<T extends LongIdentifiable,U extends LongIdentifiable,V> extends GenericBiPartiteNode<Classification<T,U,V>, Classification<U,T,V>> implements ClassificationNode<T,U,V>{

    public GenericClassificationNode(Classification<T, U, V> dataTypeA, Classification<U, T, V> dataTypeB) {
        super(dataTypeA, dataTypeB);
    }
}
