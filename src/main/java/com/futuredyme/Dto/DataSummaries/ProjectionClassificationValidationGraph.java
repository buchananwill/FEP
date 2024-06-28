package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Dto.Generic.Graph.BlankNodeGraph;
import org.javatozod.GenerateZodSchema;

import java.util.Map;

@GenerateZodSchema
public record ProjectionClassificationValidationGraph(BlankNodeGraph classificationGraph, Map<Long, BandwidthValidationTraversal> validationTraversalMap) {
}
