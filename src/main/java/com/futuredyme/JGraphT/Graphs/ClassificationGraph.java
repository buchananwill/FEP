package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.JGraphT.Nodes.ClassificationNode;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import org.jgrapht.Graph;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ClassificationGraph<T extends LongIdentifiable,U extends LongIdentifiable,V, E> extends Graph<ClassificationNode<T,U,V>, E> {
    Classification<T, U, V> getClassificationA(T TypeA);

    Classification<U, T, V> getClassificationB(U TypeB);

    Set<Classification<T,U,V>> getAllTypeAReferences();

    LinkedHashMap<Set<Classification<T, U, V>>, Set<Classification<U, T, V>>>
    getBreadthFirstConnectedComponent(Classification<T, U, V> classification);


    LinkedHashMap<Set<Classification<T, U, V>>, List<Integer>> computeConcurrencyDeltaAndLimitMap(T TypeAThisRequest, Map<T, Integer> TypeABandwidthMap);
}
