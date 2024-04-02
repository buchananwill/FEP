package com.futuredyme.ServiceLayers.Dto.Generic;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;

import java.util.Map;
import java.util.function.Function;

public record DataNode<T>(
        T data,
        Long id,
        Integer distanceFromRoot
) {

}
