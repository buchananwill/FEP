package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Graphs.TessellationGraph;

import java.util.*;
import java.util.stream.Collectors;

/**
 *  IMMUTABLE DATA STRUCTURE - ANY MODIFICATIONS RETURN A COPY OF THE EXISTING GRAPH, WITH THE MODIFICATION.
 * **/
public class LessonCycleGraph implements TessellationGraph<TimetablePeriod> {

    private final Set<CanTessellate<TimetablePeriod>> nodes;

    private final Map<CanTessellate<TimetablePeriod>, Set<CanTessellate<TimetablePeriod>>> connections = new HashMap<>();

    private Set<LessonCycleClique> balancedCliques;

    public LessonCycleGraph(Set<CanTessellate<TimetablePeriod>> nodes) {
        this.nodes = nodes;
        nodes.forEach(node -> connections.put(node, getPossibleConnections(node)));
        generateBalancedCliques();
    }

    private void generateBalancedCliques() {
        Set<LessonCycleClique> cliques = new HashSet<>();
        for (CanTessellate<TimetablePeriod> node : nodes
             ) {
            Set<LessonCycleClique> compatibleCliques =
                    cliques.stream()
                            .filter(clique -> clique.canJoin(node))
                            .collect(Collectors.toSet());
            if (compatibleCliques.isEmpty()) cliques.add(new LessonCycleClique(Collections.singleton(node)));
            else {
                System.out.println("Number of compatible cliques: " + compatibleCliques.size() + " of " + cliques.size());

                for (LessonCycleClique clique:compatibleCliques
                     ) {
                    cliques.add((LessonCycleClique) clique.join(node));
                }
                System.out.println("Cliques now: " + cliques.size());

            }
        }

        System.out.println("Total possible cliques: " + cliques.size());

        balanceCliqueSize(cliques);
    }

    private void balanceCliqueSize(Set<LessonCycleClique> cliques) {
        Set<LessonCycleClique> balancedCliques = new HashSet<>();
        List<LessonCycleClique> cliquesToAddBack = new ArrayList<>();

        while (!cliques.isEmpty()) {
            Optional<LessonCycleClique> largestCliqueOPt = cliques.stream().max(LessonCycleClique::compareTo);
            LessonCycleClique largestClique = largestCliqueOPt.orElseThrow(); // Throw an exception if the Optional is empty

            cliques.remove(largestClique);
            balancedCliques.add(largestClique);

            // Create an iterator for the cliques set
            Iterator<LessonCycleClique> cliqueIterator = cliques.iterator();

            // Iterate over the cliques
            while (cliqueIterator.hasNext()) {
                LessonCycleClique clique = cliqueIterator.next();
                boolean overlapsWithSmallestClique = largestClique.getAllNodes().stream().anyMatch(clique::contains);

                if (overlapsWithSmallestClique) {
                    // Create a copy of the current clique with overlapping nodes removed
                    LessonCycleClique updatedClique = (LessonCycleClique) clique.leaveAll(largestClique.getAllNodes());

                    // Remove the current clique from the iterator and the cliques set
                    cliqueIterator.remove();

                    // If the updated clique is not empty, add it to the list of cliques to be added back
                    if (updatedClique.nodeCount() > 0) {
                        cliquesToAddBack.add(updatedClique);
                    }
                }
            }

            // Add the updated cliques back to the cliques set
            cliques.addAll(cliquesToAddBack);
            // Clear the list of cliques to add back for the next iteration
            cliquesToAddBack.clear();
        }

        this.balancedCliques = balancedCliques;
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

    public Set<CanTessellate<TimetablePeriod>> getPossibleConnections(CanTessellate<TimetablePeriod> specificNode) {
        return nodes.stream()
                .filter(otherNode -> this.nodesCanConnect(specificNode, otherNode))
                .collect(Collectors.toSet());
    }

    private boolean nodesCanConnect(CanTessellate<TimetablePeriod> node1, CanTessellate<TimetablePeriod> node2) {
        Set<TimetablePeriod> node1Shape = node1.getShape();
        Set<TimetablePeriod> node2Shape = node2.getShape();
        return node1Shape.stream().noneMatch(node2Shape::contains);
    }

    @Override
    public boolean canJoin(CanTessellate<TimetablePeriod> node) {
        return nodes.stream().anyMatch(otherNode -> this.nodesCanConnect(node, otherNode));
    }

    @Override
    public boolean contains(CanTessellate<TimetablePeriod> node) {
        return nodes.contains(node);
    }

    @Override
    public TessellationGraph<TimetablePeriod> join(CanTessellate<TimetablePeriod> node) {
        if (canJoin(node)) {
            Set<CanTessellate<TimetablePeriod>> updatedNodes = new HashSet<>(nodes);
            updatedNodes.add(node);
            return new LessonCycleGraph(updatedNodes);
        } else throw new IllegalArgumentException(node + " not able to join " + this);
    }

    @Override
    public TessellationGraph<TimetablePeriod> leave(CanTessellate<TimetablePeriod> node) {
        if (contains(node)) {
            Set<CanTessellate<TimetablePeriod>> updatedNodes = new HashSet<>(nodes);
            updatedNodes.remove(node);
            return new LessonCycleGraph(updatedNodes);
        } else throw new IllegalArgumentException(node + " not in " + this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LessonCycleGraph that = (LessonCycleGraph) o;
        return Objects.equals(nodes, that.nodes) && Objects.equals(connections, that.connections);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nodes, connections);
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

    public Set<LessonCycleClique> getBalancedCliques() {
        return balancedCliques;
    }
}
