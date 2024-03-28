package com.futuredyme.ServiceLayers.Dto.Generic;

import java.util.List;

public record IntersectionTableRequestBody<T, U>(
        List<T> idListTypeT,
        List<U> idListTypeU
) {


}
