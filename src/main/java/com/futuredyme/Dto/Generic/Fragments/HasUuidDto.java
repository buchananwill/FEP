package com.futuredyme.Dto.Generic.Fragments;

import com.futuredyme.Entities.Interfaces.UuidIdentifiable;
import org.javatozod.GenerateZodSchema;

import java.util.UUID;

@GenerateZodSchema
public class HasUuidDto implements UuidIdentifiable {

    private final UUID id;

    public HasUuidDto(UUID id) {
        this.id = id;
    }

    @Override
    public UUID getId() {
        return id;
    }
}
