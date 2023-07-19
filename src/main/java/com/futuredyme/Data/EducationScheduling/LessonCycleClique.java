package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Graphs.TessellationGraph;

import java.util.*;
import java.util.stream.Collectors;

// A specific type of graph where all the nodes are connected.
public class LessonCycleClique implements TessellationGraph<TimetablePeriod> {
    private final Set<CanTessellate<TimetablePeriod>> nodes;

    public LessonCycleClique(Set<CanTessellate<TimetablePeriod>> nodes) {
        this.nodes = nodes;
    }

    @Override
    public int nodeCount() {
        return nodes.size();
    }

    @Override
    public int sizeInU() {
        return nodes.stream().mapToInt(CanTessellate::getSize).sum();
    }

    @Override
    public Set<CanTessellate<TimetablePeriod>> getAllNodes() {
        return new HashSet<>(nodes);
    }


    private boolean nodesCanConnect(CanTessellate<TimetablePeriod> node1, CanTessellate<TimetablePeriod> node2) {
        Set<TimetablePeriod> node1Shape = node1.getShape();
        Set<TimetablePeriod> node2Shape = node2.getShape();
        return node1Shape.stream().noneMatch(node2Shape::contains);
    }

    @Override
    public boolean canJoin(CanTessellate<TimetablePeriod> node) {
        return nodes.stream().allMatch(otherNode -> this.nodesCanConnect(node, otherNode));
    }

    @Override
    public boolean contains(CanTessellate<TimetablePeriod> node) {
        return nodes.contains(node);
    }

    @Override
    public TessellationGraph<TimetablePeriod> join(CanTessellate<TimetablePeriod> node) {
        if (canJoin(node)) {
            Set<CanTessellate<TimetablePeriod>> updatedNodes = new HashSet<>(nodes);
            updatedNodes.add(node);  // Add the new node
            return new LessonCycleClique(updatedNodes);
        } else throw new IllegalArgumentException(node + " not able to join " + this);
    }


    @Override
    public TessellationGraph<TimetablePeriod> leave(CanTessellate<TimetablePeriod> node) {
            Set<CanTessellate<TimetablePeriod>> updatedNodes = new HashSet<>(nodes);
        if (contains(node)) {
            updatedNodes.remove(node);
        }
            return new LessonCycleClique(updatedNodes);  // Return a new Clique, not Graph
    }

    public TessellationGraph<TimetablePeriod> leaveAll(Collection<CanTessellate<TimetablePeriod>> nodesLeaving) {
        Set<CanTessellate<TimetablePeriod>> updatedNodes = new HashSet<>(nodes);
        for (CanTessellate<TimetablePeriod> node:nodesLeaving) {
            if (contains(node)) {
                updatedNodes.remove(node);
            }
        }
            return new LessonCycleClique(updatedNodes);  // Return a new Clique, not Graph
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LessonCycleClique that = (LessonCycleClique) o;
        return Objects.equals(nodes, that.nodes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nodes);
    }


    @Override
    public int compareTo(TessellationGraph<TimetablePeriod> o) {
        int sizeComparison = this.sizeInU() - o.sizeInU();
        int densityComparison = this.nodeCount() - o.nodeCount();
        if (sizeComparison != 0) return sizeComparison;
        else if (densityComparison != 0) return densityComparison;
        else if (!this.equals(o)) return this.hashCode() - o.hashCode();
        else return 0;
    }

    @Override
    public String toString() {
        return "LessonCycleClique{" +
                "nodes=" + nodes +
                '}';
    }
}
