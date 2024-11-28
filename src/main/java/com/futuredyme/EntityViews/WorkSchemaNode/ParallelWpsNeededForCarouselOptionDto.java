package com.futuredyme.EntityViews.WorkSchemaNode;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.io.Serializable;

/**
 * DTO for {@link ParallelWpsNeededForCarouselOption}
 */
public record ParallelWpsNeededForCarouselOptionDto(Long carouselOptionId, Long workProjectSeriesSchemaId,
                                                    Float breakpoint, Long userCount,
                                                    Double coursesNeeded) implements Serializable, LongIdentifiable {
  @Override
  public Long getId() {
    return carouselOptionId;
  }
}