package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

public record ClosureDto<I>(
        I childId,
        I parentId,
        Integer depth,
        Long id
) {


}
