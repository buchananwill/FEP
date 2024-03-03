package com.futuredyme.ServiceLayers.Dto.Interfaces;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;

public interface NodeDtoWrapper<N, W> extends LongIdentifiable {
    W unWrapNode();

}
