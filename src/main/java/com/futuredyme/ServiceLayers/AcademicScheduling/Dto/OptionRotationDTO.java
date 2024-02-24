package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record OptionRotationDTO(List<Integer> studentIdList, List<Integer> carouselOptionIdList, Integer rotationDirection) {
}
