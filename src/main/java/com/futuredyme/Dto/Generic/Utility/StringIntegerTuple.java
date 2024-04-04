package com.futuredyme.Dto.Generic.Utility;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record StringIntegerTuple(String name, Integer value) {
}
