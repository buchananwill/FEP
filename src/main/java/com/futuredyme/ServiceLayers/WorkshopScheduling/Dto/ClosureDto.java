package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import org.javatozod.GenerateZodSchema;

/**
 * <strong>This naming convention mirrors the D3 Links objects.</strong>
 *
 * */
@GenerateZodSchema
public record ClosureDto(
        Long source, // Child
        Long target, // Parent
        Integer value, // Closure depth
        Long id, // Id of the closure

        Float weighting
) {




    public static ClosureDto extractWithLongId(Closure<? extends LongIdentifiable,? extends LongIdentifiable> closure) {
        return new ClosureDto(
                closure.getChild().getId(),
                closure.getParent().getId(),
                closure.getDepth(),
                closure.getId(),
                closure.getWeighting()
        );
    }
}
