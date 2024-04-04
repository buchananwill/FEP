package com.futuredyme.Dto.Generic.Graph;

public record DataNode<T>(
        T data,
        Long id,
        Integer distanceFromRoot
) {

}
