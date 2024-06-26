package com.futuredyme.Dto.DataSummaries;

import java.util.List;

public record BandwidthValidationLayer(Long rootClassificationId, Integer residualBandwidth, List<Long> taskClassificationIdList, List<Long> resourceClassificationIdList) {
}
