package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record StringIntegerTuple(String name, Integer value) {
}
