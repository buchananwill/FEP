package com.futuredyme.Dto.Generic.Utility;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record LongIdStringNameTuple(Long id, String name) {
}
