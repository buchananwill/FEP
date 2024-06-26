package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Dto.Generic.Graph.BlankNodeGraph;

import java.util.Map;

public record ProjectionClassificationValidationGraph(BlankNodeGraph classificationGraph, Map<Long, BandwidthValidationTraversal> validationTraversalMap) {
}
