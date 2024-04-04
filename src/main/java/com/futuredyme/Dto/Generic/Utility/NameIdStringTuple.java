package com.futuredyme.Dto.Generic.Utility;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record NameIdStringTuple(String name, String id) {
}
