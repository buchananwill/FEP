package com.futuredyme.JGraphT.Nodes;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;

public class GenericClassificationNode<T extends LongIdentifiable,U extends LongIdentifiable,V> extends GenericBiPartiteNode<BandwidthClassification<T,U,V>, BandwidthClassification<U,T,V>> implements ClassificationNode<T,U,V>{

    public GenericClassificationNode(BandwidthClassification<T, U, V> dataTypeA, BandwidthClassification<U, T, V> dataTypeB) {
        super(dataTypeA, dataTypeB);
    }
}
