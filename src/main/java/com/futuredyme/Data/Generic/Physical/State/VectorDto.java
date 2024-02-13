package com.futuredyme.Data.Generic.Physical.State;

import java.io.Serializable;

/**
 * DTO for {@link Vector}
 */
public record VectorDto(Double deltaX, Double deltaY, Double deltaZ) implements Serializable {
    public static VectorDto extract(Vector vector) {
        return new VectorDto(
                vector.getDeltaX(),
                vector.getDeltaY(),
                vector.getDeltaZ()
        );
    }
}