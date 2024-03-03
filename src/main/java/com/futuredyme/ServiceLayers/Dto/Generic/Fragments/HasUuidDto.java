package com.futuredyme.ServiceLayers.Dto.Generic.Fragments;

import com.futuredyme.Data.Generic.Interfaces.UuidIdentifiable;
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
