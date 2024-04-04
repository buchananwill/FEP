package com.futuredyme.Dto.Bespoke;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record SubjectContactTimeDTO(String subject, Integer periods, long teachers, double perTeacher) {

}
