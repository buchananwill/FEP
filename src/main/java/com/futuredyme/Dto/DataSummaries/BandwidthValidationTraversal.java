package com.futuredyme.Dto.DataSummaries;

import java.util.List;

public record BandwidthValidationTraversal(
        Long id, // matches the id of the root BandwidthClassification node.
        List<BandwidthValidationLayer> layers
) {
}
