package com.futuredyme.ServiceLayers.Dto.Workshop;

import com.futuredyme.Data.Generic.Physical.State.Transformation;
import com.futuredyme.ServiceLayers.Dto.Generic.VectorDto;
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