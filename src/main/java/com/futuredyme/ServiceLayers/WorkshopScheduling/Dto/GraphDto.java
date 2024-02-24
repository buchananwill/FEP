package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import java.util.List;

public record GraphDto<T>(
        List<DataNode<T>> nodes,
        List<ClosureDto> closureDtos
) {
}
