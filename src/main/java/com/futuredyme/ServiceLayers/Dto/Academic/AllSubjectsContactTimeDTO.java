package com.futuredyme.ServiceLayers.Dto.Academic;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record AllSubjectsContactTimeDTO(List<SubjectContactTimeDTO> allItems) {
}
