package com.futuredyme.Dto.DataSummaries;

import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record BandwidthValidationTraversal(
        Long id, // matches the id of the root BandwidthClassification node.
        List<BandwidthValidationLayer> layers
) {
}
