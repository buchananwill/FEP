package com.futuredyme.Dto;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record SuitabilityPostRequest(
        WorkTaskTypeListMatrix workTaskTypeMatrix,
        List<String> roleTypeNames,
        Float rating) {

}
