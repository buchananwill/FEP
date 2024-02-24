package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Physical.State.Transformation;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;

/**
 * DTO for {@link Transformation}
 */
@GenerateZodSchema
public record TransformationDto(VectorDto displacement, VectorDto rotation, Boolean attached) implements Serializable {
    public static TransformationDto extract(Transformation state) {
        return new TransformationDto(
                VectorDto.extract(state.getDisplacement()),
                VectorDto.extract(state.getRotation()),
                state.getAttached()
        );
    }
}