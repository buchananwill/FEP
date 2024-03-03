package com.futuredyme.ServiceLayers.Dto.Generic;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record NameIdStringTuple(String name, String id) {
}
