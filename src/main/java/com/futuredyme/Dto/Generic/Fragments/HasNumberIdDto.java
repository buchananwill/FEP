package com.futuredyme.Dto.Generic.Fragments;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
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
