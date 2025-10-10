package com.futuredyme.Entities.Closures;

import com.futuredyme.ServiceLayers.Utils.MappingFunctions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    void cloneNodes(List<N> nodes) {
        resetMaps(nodes);
        createNewNodes();
        copyOldNodeData();
        attachClosuresBetweenNewNodes();
        resetMaps(List.of());
    }


    private void resetMaps(List<N> nodes) {
        newNodes.clear();
        oldNodes.clear();
        oldIdToNewId.clear();
        oldNodes.putAll(MappingFunctions.mapIdsToEntities(nodes));
    }

    private void createNewNodes() {
        List<N> createdNodes = batchCreateNodes.apply(oldNodes.size());
        List<Long> oldIdList = new ArrayList<>(oldNodes.keySet());
        for (int listIndex = 0; listIndex < createdNodes.size(); listIndex++) {
            oldIdToNewId.put(oldIdList.get(listIndex), createdNodes.get(listIndex).getId());
        }
    }

    private void copyOldNodeData() {
        oldIdToNewId.forEach((oldId, newId) -> {
            N oldNode = oldNodes.get(oldId);
            N newNode = newNodes.get(newId);
            copyFromFirstToSecond.accept(oldNode, newNode);
        });
    }

    private void attachClosuresBetweenNewNodes() {
        oldIdToNewId.forEach((oldId, newId) -> {
            N oldNode = oldNodes.get(oldId);
            N newNode = newNodes.get(newId);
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
}
