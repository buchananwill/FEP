package com.futuredyme.Dto.Interfaces;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface IntersectionDto<A, B> {
    @JsonIgnore
    A getIdEntityA();
    @JsonIgnore
    B getIdEntityB();
}
