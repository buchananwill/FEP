package com.futuredyme.Dto.Bespoke;

import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record LessonAllocationInit(
        Integer totalPeriods,
        Integer doubleLessons
) {
}
