package com.futuredyme.Dto.Generic.Graph;

import com.futuredyme.Entities.Interfaces.Identifiable;

public record DataNodeDto<T extends Identifiable<?>>(
        T data,
        Long id,
        Integer distanceFromRoot
) {

}
