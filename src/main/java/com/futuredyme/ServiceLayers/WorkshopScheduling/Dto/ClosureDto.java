package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.Physical.Product.ProductComponentClosure;
import org.javatozod.GenerateZodSchema;

import java.util.function.Function;


public record ClosureDto<I>(
        I childId,
        I parentId,
        Integer depth,
        Long id
) {




    public static ClosureDto<Long> extractWithLongId(Closure<? extends LongIdentifiable,? extends LongIdentifiable> closure) {
        return new ClosureDto<>(
                closure.getChild().getId(),
                closure.getParent().getId(),
                closure.getDepth(),
                closure.getId()
        );
    }
}
