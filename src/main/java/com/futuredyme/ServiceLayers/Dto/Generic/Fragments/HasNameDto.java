package com.futuredyme.ServiceLayers.Dto.Generic.Fragments;

import com.futuredyme.Data.Generic.Interfaces.Nameable;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public class HasNameDto implements Nameable {

    @Override
    public void setName(String name) {
        this.name = name;
    }

    private String name;

    public HasNameDto(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}
