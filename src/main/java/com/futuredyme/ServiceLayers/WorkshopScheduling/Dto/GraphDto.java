package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import java.util.List;

public record GraphDto<T, I>(
        List<T> nodes,
        List<ClosureDto<I>> closureDtos
) {
}
