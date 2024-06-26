package com.futuredyme.Dto.DataSummaries;

import java.util.List;

public record BandwidthValidationTraversal(Long rootClassificationId, List<BandwidthValidationLayer> layers) {
}
