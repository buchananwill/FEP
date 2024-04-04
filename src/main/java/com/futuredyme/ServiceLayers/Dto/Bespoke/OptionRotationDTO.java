package com.futuredyme.ServiceLayers.Dto.Bespoke;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record OptionRotationDTO(List<Long> studentIdList, List<Long> carouselOptionIdList, Integer rotationDirection) {
}
