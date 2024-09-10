package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.JGraphT.Nodes.ClassificationNode;
import com.futuredyme.Scheduling.Cache.ClassificationComponentTraversalMap;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import org.jgrapht.Graph;

import java.util.*;
import java.util.function.BiPredicate;

public interface ClassificationGraph<T extends LongIdentifiable,U extends LongIdentifiable,V, E> extends Graph<ClassificationNode<T,U,V>, E> {
    Classification<T, U, V> getClassificationA(T TypeA);

    Classification<U, T, V> getClassificationB(U TypeB);

    Set<Classification<U, T, V>> getConnectedClassifications(Classification<T, U, V> classification);

    Set<Classification<T,U,V>> getAllTypeAReferences();

    LinkedHashMap<Set<Classification<T, U, V>>, Set<Classification<U, T, V>>>
    getBreadthFirstConnectedComponent(Classification<T, U, V> classification, Comparator<Classification<T, U, V>> comparator);


    ClassificationComponentTraversalMap<T,U,V> computeConcurrencyDeltaAndLimitMap(T TypeAThisRequest, Map<T, Integer> TypeABandwidthMap, Comparator<Classification<T, U, V>> comparator);

    LinkedHashMap<Classification<T, U, V>, Boolean> computeTraversalWithPredicate(T nodeOfTypeA, Comparator<Classification<T, U, V>> comparator, BiPredicate<Set<T>, Set<U>> resourceInspectionPredicate);
}
