package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;

import java.util.Map;
import java.util.function.Function;

public record DataNode<T>(
        T data,
        Long id,
        Integer distanceFromRoot
) {
    public static <T extends LongIdentifiable> Function<T, DataNode<T>> getNodeMappingFunction(Map<Long, Integer> depthFromRootMap) {
        return (T data) -> new DataNode<>(data, data.getId(), depthFromRootMap.get(data.getId()));
    }
}
