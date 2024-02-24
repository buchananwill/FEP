package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record AllSubjectsContactTimeDTO(List<SubjectContactTimeDTO> allItems) {
}
