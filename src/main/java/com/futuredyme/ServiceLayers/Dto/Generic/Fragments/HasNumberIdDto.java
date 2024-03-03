package com.futuredyme.ServiceLayers.Dto.Generic.Fragments;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public class HasNumberIdDto implements LongIdentifiable {

    private final Long id;

    public HasNumberIdDto(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
