package com.futuredyme.Dto.Generic.Graph;

import com.futuredyme.Entities.Interfaces.Identifiable;

import java.util.List;

public record GraphDto<T extends Identifiable<?>>(
        List<DataNodeDto<T>> nodes,
        List<ClosureDto> closureDtos
) {
}
