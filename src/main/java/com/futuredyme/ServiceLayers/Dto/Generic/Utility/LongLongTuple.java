package com.futuredyme.ServiceLayers.Dto.Generic.Utility;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record LongLongTuple(Long longOne, Long longTwo) {
}
