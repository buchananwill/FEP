package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Generic.Data.PhysicalAssets.AssetClosure;

public record ClosureDto<I>(
        I childId,
        I parentId,
        Integer depth,
        Long id
) {


}
