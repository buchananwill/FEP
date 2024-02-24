package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record LongIdStringNameTuple(Long id, String name) {
}
