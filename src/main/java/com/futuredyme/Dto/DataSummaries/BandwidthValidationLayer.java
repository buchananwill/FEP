package com.futuredyme.Dto.DataSummaries;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record BandwidthValidationLayer(Long rootClassificationId, Integer residualBandwidth, List<Long> taskClassificationIdList, List<Long> resourceClassificationIdList) {
}
