package com.futuredyme.Dto.Generic.Fragments;

import com.futuredyme.Dto.Interfaces.DescribableDto;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public class HasDescription implements DescribableDto {

    private final String description;

    public HasDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
