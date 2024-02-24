package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record SubjectContactTimeDTO(String subject, Integer periods, Integer teachers, double perTeacher) {

}
