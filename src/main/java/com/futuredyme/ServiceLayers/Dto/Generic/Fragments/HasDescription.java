package com.futuredyme.ServiceLayers.Dto.Generic.Fragments;

import com.futuredyme.ServiceLayers.Dto.Interfaces.Describable;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public class HasDescription implements Describable {

    private final String description;

    public HasDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
