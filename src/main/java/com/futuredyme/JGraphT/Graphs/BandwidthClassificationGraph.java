package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.JGraphT.Nodes.ClassificationNode;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import org.jgrapht.Graph;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface BandwidthClassificationGraph<T extends LongIdentifiable,U extends LongIdentifiable,V, E> extends Graph<ClassificationNode<T,U,V>, E> {
    BandwidthClassification<T, U, V> getClassificationA(T TypeA);

    BandwidthClassification<U, T, V> getClassificationB(U TypeB);

    Set<BandwidthClassification<T,U,V>> getAllTypeAReferences();

    LinkedHashMap<Set<BandwidthClassification<T, U, V>>, Set<BandwidthClassification<U, T, V>>>
    getBreadthFirstConnectedComponent(BandwidthClassification<T, U, V> classification);


    LinkedHashMap<Set<BandwidthClassification<T, U, V>>, List<Integer>> computeConcurrencyDeltaAndLimitMap(T TypeAThisRequest, Map<T, Integer> TypeABandwidthMap);
}
