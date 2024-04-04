package com.futuredyme.ServiceLayers.Dto.Bespoke;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record AllSubjectsContactTimeDTO(List<SubjectContactTimeDTO> allItems) {
}
