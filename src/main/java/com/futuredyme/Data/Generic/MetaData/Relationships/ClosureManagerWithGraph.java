package com.futuredyme.Data.Generic.MetaData.Relationships;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class ClosureManagerWithGraph<N extends ClosureNodeWithGraph<N, C, G>, C extends ClosureWithGraph<N, C, G>, G extends ClosureGraph<N,C,G>> extends ClosureManager<N, C>{

    private G attachmentGraph;

    public ClosureManagerWithGraph(N child, G attachmentGraph, BiFunction<N, N, C> parentChildClosureConstructor) {
        super(child, parentChildClosureConstructor);
        this.attachmentGraph = attachmentGraph;
    }

    public ClosureManagerWithGraph(N child, BiFunction<N, N, C> parentChildClosureConstructor) {
        super(child, parentChildClosureConstructor);
    }

    @Override
    public void addRecursiveRelationship() {
        C closure = getChild().attachToClosure(getChild(), 0, attachmentGraph);
        addClosure(closure);
    }

    public List<C> getAllClosures(G graph) {
        return super.getAllClosures().stream().filter(c -> c.getGraph().equals(graph)).toList();
    }

    public void attachParent(N parent, G graph) {
        List<C> proposedHierarchy = parent.getClosuresAsChild().stream().filter(c -> c.getGraph().equals(graph)).toList();
        this.validateNewClosures(proposedHierarchy);
        N child = this.getChild();
        List<C> closuresAsParent = child.getClosuresAsParent();
        this.propagateClosuresToChildren(closuresAsParent, proposedHierarchy);
    }

    public List<C> detachParents(G graph) {
        N child = getChild();
        List<C> closuresForThisGraph = child.getClosuresAsChild(graph).stream().filter(c -> !c.getParent().equals(child)).collect(Collectors.toCollection(ArrayList::new));
        child.getClosuresAsParent().stream().filter(c -> c.getGraph().equals(graph)).forEach(closuresForThisGraph::add);
        return closuresForThisGraph;

    }

    public List<C> filterClosuresForGraph(List<C> closures, G graph) {
        return closures.stream().filter(c -> c.getGraph().equals(graph)).toList();
    }

    public Set<N> getAllNodes(G graph) {
        return getAllClosures(graph).stream().map(C::getNodes).flatMap(List::stream).collect(Collectors.toSet());
    }

    @Override
    public List<C> detachFromParents() {
        return getChild().getClosuresAsChild().stream().filter(c -> !c.getParent().equals(getChild()))
                .toList()
                .stream()
                .map(ClosureWithGraph::getGraph)
                .distinct()
                .map(this::detachParents)
                .flatMap(List::stream)
                .toList();
    }
}
