package com.futuredyme.Dto;

import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link WorkProjectSeriesNodeLink}
 */
public record WorkProjectSeriesNodeLinkDto(
        Long id,
        UUID workProjectSeriesId,
        UUID outcomeId) implements Serializable {
}