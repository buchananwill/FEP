package com.futuredyme.EntityViews.time;

import java.io.Serializable;

/**
 * DTO for {@link CycleSubspanIndex}
 */
public record CycleSubspanIndexDto(Long id, Integer cycleSubspanIndex, Long cycleId) implements Serializable {
}