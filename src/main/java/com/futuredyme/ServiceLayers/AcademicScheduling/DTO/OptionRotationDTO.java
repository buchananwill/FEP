package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import java.util.List;

public record OptionRotationDTO(List<Integer> studentIdList, List<Integer> carouselOptionIdList, Integer rotationDirection) {
}
