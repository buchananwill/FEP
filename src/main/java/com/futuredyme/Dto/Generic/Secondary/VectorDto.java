package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Entities.Physical.Product.Vector;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link Vector}
 */
@GenerateZodSchema
public record VectorDto(Double deltaX, Double deltaY, Double deltaZ) implements Serializable {
    public static VectorDto extract(Vector vector) {
        return new VectorDto(
                vector.getDeltaX(),
                vector.getDeltaY(),
                vector.getDeltaZ()
        );
    }
}