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
        Long id, // Id of the closure
        String closureType, // T.class
        Long target, // Parent
        Long source, // Child
        Integer value, // Closure depth
        Float weighting
) {




    public static ClosureDto extractWithLongId(Closure<? extends LongIdentifiable,? extends LongIdentifiable> closure) {
        return new ClosureDto(
                closure.getId(),
                closure.getClass().getTypeName(),
                closure.getParent().getId(),
                closure.getChild().getId(),
                closure.getDepth(),
                closure.getWeighting()
        );
    }
}
