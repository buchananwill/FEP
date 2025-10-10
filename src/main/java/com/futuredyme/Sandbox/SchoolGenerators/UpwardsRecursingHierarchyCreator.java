package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * From a DTO source where
 * - all the nodes of the graph are provided
 * - children list their parents
 * a complete hierarchy will be instantiated and edges connected.
 * */
public class UpwardsRecursingHierarchyCreator<Dto, Entity extends ClosureNode<Entity,?>> {

    private final Function<Dto, Entity> entityFunction;

    private final Consumer<List<Entity>> notifyEntitiesCreated;

    public UpwardsRecursingHierarchyCreator(Function<Dto, Entity> entityFunction, Consumer<List<Entity>> notifyEntitiesCreated) {
        this.entityFunction = entityFunction;
        this.notifyEntitiesCreated = notifyEntitiesCreated;
    }

    public Map<Dto, Entity> createHierarchy(UpwardsRecursingHierarchyInputSource<Dto> inputSource) {
        Map<Dto, Entity> collect = inputSource.getDtoSet().stream().collect(Collectors.toMap(
                Function.identity(),
                entityFunction
        ));
        notifyEntitiesCreated.accept(new ArrayList<>(collect.values()));
        collect.keySet()
                .forEach(dto -> {
            Entity entity = collect.get(dto);
            ClosureManager<Entity, ?> closureManager = entity.getClosureManager();
            Optional.ofNullable(inputSource.getChildToParentsMap().get(dto))
                    .stream()
                    .flatMap(Collection::stream)
                    .map(collect::get)
                    .filter(Objects::nonNull)
                    .forEach(closureManager::attachToParent);
        });
        return collect;
    }


}
