package com.futuredyme.ServiceLayers.Dto.Generic;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record StringIntegerTuple(String name, Integer value) {
}
