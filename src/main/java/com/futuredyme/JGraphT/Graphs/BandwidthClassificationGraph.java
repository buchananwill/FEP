package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import org.jgrapht.Graph;

import java.util.Set;

public interface BandwidthClassificationGraph<T extends LongIdentifiable,U extends LongIdentifiable,V, E> extends Graph<BiPartiteNode<BandwidthClassification<T,U,V>,BandwidthClassification<U,T,V>>, E> {
    BandwidthClassification<T, U, V> getClassificationA(T TypeA);

    BandwidthClassification<U, T, V> getClassificationB(U TypeB);

    public Set<BandwidthClassification<T,U,V>> getAllTypeAReferences();
}
