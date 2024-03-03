package com.futuredyme.ServiceLayers.Dto.Generic;

import java.util.List;

public record GraphDto<T>(
        List<DataNode<T>> nodes,
        List<ClosureDto> closureDtos
) {
}
