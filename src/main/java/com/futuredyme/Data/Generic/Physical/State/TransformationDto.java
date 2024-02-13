package com.futuredyme.Data.Generic.Physical.State;

import java.io.Serializable;

/**
 * DTO for {@link Transformation}
 */
public record TransformationDto(VectorDto displacement, VectorDto rotation, Boolean attached) implements Serializable {
    public static TransformationDto extract(Transformation state) {
        return new TransformationDto(
                VectorDto.extract(state.getDisplacement()),
                VectorDto.extract(state.getRotation()),
                state.getAttached()
        );
    }
}