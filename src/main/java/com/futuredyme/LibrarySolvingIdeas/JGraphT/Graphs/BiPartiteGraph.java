package com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs;

import com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes.BiPartiteNode;
import org.jgrapht.graph.SimpleWeightedGraph;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class BiPartiteGraph<A,B, E> extends SimpleWeightedGraph<BiPartiteNode<A,B>, E> {

    public Map<A, BiPartiteNode<A, B>> getaToNodeMap() {
        return Collections.unmodifiableMap(aToNodeMap);
    }

    public Map<B, BiPartiteNode<A, B>> getbToNodeMap() {
        return Collections.unmodifiableMap(bToNodeMap);
    }

    private final Map<A, BiPartiteNode<A,B>> aToNodeMap = new HashMap<>();
    private final Map<B, BiPartiteNode<A,B>> bToNodeMap = new HashMap<>();

    @Override
    public void setEdgeWeight(BiPartiteNode<A, B> sourceVertex, BiPartiteNode<A, B> targetVertex, double weight) {
        super.setEdgeWeight(sourceVertex, targetVertex, weight);
    }

    public BiPartiteGraph(Class<? extends E> edgeClass) {
        super(edgeClass);
    }

    @Override
    public BiPartiteNode<A, B> addVertex() {
        throw new IllegalArgumentException("Node must be supplied with referenced data (type A or B).");
    }

    @Override
    public boolean addVertex(BiPartiteNode<A, B> abBiPartiteNode) {
        if (abBiPartiteNode.isTypeA()) {
            aToNodeMap.put(abBiPartiteNode.getTypeAReference(), abBiPartiteNode);
        } else {
            bToNodeMap.put(abBiPartiteNode.getTypeBReference(), abBiPartiteNode);
        }
        return super.addVertex(abBiPartiteNode);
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
