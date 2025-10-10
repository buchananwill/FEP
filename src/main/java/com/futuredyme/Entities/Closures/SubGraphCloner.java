package com.futuredyme.Entities.Closures;

import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.Utils.MonoPair;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class SubGraphCloner<N extends ClosureNode<N, C>, C extends Closure<N, C>> {

    private final Map<Long, Long> oldIdToNewId = new HashMap<>();
    private final Map<Long, N> newNodes = new HashMap<>();
    private final Map<Long, N> oldNodes = new HashMap<>();
    private final Function<Integer, List<N>> batchCreateNodes;
    private final BiConsumer<N, N> copyFromFirstToSecond;

    public SubGraphCloner(Function<Integer, List<N>> batchCreateNodes, BiConsumer<N, N> copyFromFirstToSecond) {
        this.batchCreateNodes = batchCreateNodes;
        this.copyFromFirstToSecond = copyFromFirstToSecond;
    }

    /**
     * return nodes matching order of parameter list
     * */
    public List<N> cloneNodes(List<N> nodes) {
        resetMaps(nodes);
        createNewNodes();
        copyOldNodeData();
        attachClosuresBetweenNewNodes();
        List<N> newNodeList = nodes.stream()
                .map(N::getId)
                .map(oldIdToNewId::get)
                .map(newNodes::get)
                .toList();
        resetMaps(List.of());
        return newNodeList;
    }


    private void resetMaps(List<N> nodes) {
        newNodes.clear();
        oldNodes.clear();
        oldIdToNewId.clear();
        oldNodes.putAll(MappingFunctions.mapIdsToEntities(nodes));
    }

    private void createNewNodes() {
        final int nodeCount = oldNodes.size();
        List<N> createdNodes = batchCreateNodes.apply(oldNodes.size());

        List<Long> oldIdList = new ArrayList<>(oldNodes.keySet());
        oldIdList.sort(Comparator.naturalOrder());
        if (createdNodes == null || createdNodes.size() != nodeCount) {
            throw new IllegalStateException("batchCreateNodes returned " +
                    (createdNodes == null ? "null" : createdNodes.size()) +
                    " for " + nodeCount + " requested");
        }

        for (int listIndex = 0; listIndex < createdNodes.size(); listIndex++) {
            N newNode = createdNodes.get(listIndex);
            Long newNodeId = newNode.getId();
            newNodes.put(newNodeId, newNode);
            oldIdToNewId.put(oldIdList.get(listIndex), newNodeId);
        }
    }

    private void copyOldNodeData() {
        oldIdToNewId.entrySet()
                .stream()
                .map(this::fetchOldAndNewNode)
                .forEach(pair -> copyFromFirstToSecond.accept(pair.first(), pair.second()));
    }

    private void attachClosuresBetweenNewNodes() {
        oldIdToNewId.entrySet()
                .stream()
                .map(this::fetchOldAndNewNode)
                .forEach(pair -> {
            N oldNode = pair.first();
            N newNode = pair.second();
            final ClosureManager<N, C> closureManager = newNode.getClosureManager();
            oldNode.getClosuresAsChild()
                    .stream()
                    .filter(MappingFunctions::isNotRecursive)
                    .map(Closure::getParent)
                    .map(N::getId)
                    .filter(oldIdToNewId::containsKey)
                    .map(oldIdToNewId::get)
                    .map(newNodes::get)
                    .forEach(closureManager::attachToParent);
        });
    }

    private MonoPair<N> fetchOldAndNewNode(Map.@NotNull Entry<Long, Long> longLongEntry) {
        N oldNode = oldNodes.get(longLongEntry.getKey());
        N newNode = newNodes.get(longLongEntry.getValue());
        if (oldNode == null || newNode == null) {
            throw new IllegalStateException("Missing node for mapping oldId=" + longLongEntry.getKey() + " newId=" + longLongEntry.getValue());
        }
        return new MonoPair<>(oldNode, newNode);
    }
}
