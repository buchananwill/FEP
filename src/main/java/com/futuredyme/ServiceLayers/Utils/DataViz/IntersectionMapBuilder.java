package com.futuredyme.ServiceLayers.Utils.DataViz;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;

import java.util.*;

public class IntersectionMapBuilder<RowEntity, ColumnEntity, I extends IntersectionEntityRead<RowEntity, ColumnEntity>> {

    private final BiMap<RowEntity, ColumnEntity, Set<I>> intersectionMap = new HashBiMap<>();
    private final Set<I> intersectionEntities;

    public IntersectionMapBuilder(Set<I> intersectionEntities) {
        this.intersectionEntities = intersectionEntities;
        if (intersectionMap.isReallyEmpty()) {
            computeIntersectionMap();
        }
    }

    private void computeIntersectionMap() {
        for (I i : this.intersectionEntities) {
            RowEntity entityA = i.getEntityA();
            ColumnEntity entityB = i.getEntityB();
            intersectionMap.computeIfAbsent(entityA, entityB, key -> new HashSet<>() {
            }).add(i);
        }
    }

    public BiMap<RowEntity, ColumnEntity, Set<I>> getIntersectionMap() {

        return intersectionMap;
    }

    public List<Set<I>> getIntersectionSets() {
        return intersectionMap.values()
                .stream()
                .map(Map::values)
                .flatMap(Collection::stream)
                .toList();
    }

}
