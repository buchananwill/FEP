package com.futuredyme.ServiceLayers.Dto.Generic;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record LongIdStringNameTuple(Long id, String name) {
}
