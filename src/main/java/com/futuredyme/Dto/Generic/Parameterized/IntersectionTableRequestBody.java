package com.futuredyme.Dto.Generic.Parameterized;

import java.util.List;

public record IntersectionTableRequestBody<T, U>(
        List<T> idListTypeT,
        List<U> idListTypeU
) {


}
