package com.futuredyme.ServiceLayers.Dto.Academic;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record SubjectContactTimeDTO(String subject, Integer periods, long teachers, double perTeacher) {

}
