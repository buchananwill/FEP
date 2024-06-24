package com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.Build.Jank.WorkTaskTypeGraphComponent;
import org.jgrapht.Graph;
import org.jgrapht.Graphs;
import org.jgrapht.graph.SimpleWeightedGraph;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class BiPartiteGraph<A,B, E> extends SimpleWeightedGraph<BiPartiteNode<A,B>, E> {
    @Override
    public void setEdgeWeight(BiPartiteNode<A, B> sourceVertex, BiPartiteNode<A, B> targetVertex, double weight) {
        super.setEdgeWeight(sourceVertex, targetVertex, weight);
    }

    public BiPartiteGraph(Class<? extends E> edgeClass) {
        super(edgeClass);
    }

    public BiPartiteGraph(Supplier<BiPartiteNode<A, B>> vertexSupplier, Supplier<E> edgeSupplier) {
        super(vertexSupplier, edgeSupplier);
    }

    @Override
    public E addEdge(BiPartiteNode<A, B> sourceVertex, BiPartiteNode<A, B> targetVertex) {
        if (!sourceVertex.isTypeA() || targetVertex.isTypeA()) throw new IllegalArgumentException("Source vertex must be Type A. Target vertex must be Type B");
        return super.addEdge(sourceVertex, targetVertex);
    }

    @Override
    public boolean addEdge(BiPartiteNode<A, B> sourceVertex, BiPartiteNode<A, B> targetVertex, E e) {
        if (!sourceVertex.isTypeA() || targetVertex.isTypeA()) throw new IllegalArgumentException("Source vertex must be Type A. Target vertex must be Type B");
        return super.addEdge(sourceVertex, targetVertex, e);
    }

    public Set<A> getAllTypeAReferences() {
        return this.vertexSet().stream().filter(BiPartiteNode::isTypeA).map(BiPartiteNode::getTypeAReference).collect(Collectors.toSet());
    }

}
