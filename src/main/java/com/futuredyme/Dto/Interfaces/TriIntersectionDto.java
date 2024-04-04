package com.futuredyme.Dto.Interfaces;

import com.futuredyme.Dto.Interfaces.IntersectionDto;

public interface TriIntersectionDto<A, B, C> extends IntersectionDto<A, B> {
    C getIdEntityC();
}
