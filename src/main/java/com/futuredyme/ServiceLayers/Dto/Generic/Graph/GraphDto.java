package com.futuredyme.ServiceLayers.Dto.Generic.Graph;

import java.util.List;

public record GraphDto<T>(
        List<DataNode<T>> nodes,
        List<ClosureDto> closureDtos
) {
}
