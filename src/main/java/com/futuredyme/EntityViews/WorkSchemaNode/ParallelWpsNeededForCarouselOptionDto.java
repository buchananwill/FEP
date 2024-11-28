package com.futuredyme.EntityViews.WorkSchemaNode;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.io.Serializable;

/**
 * DTO for {@link ParallelWpsNeededForCarouselOption}
 */
public record ParallelWpsNeededForCarouselOptionDto(Long carouselOptionId, Long workProjectSeriesSchemaId,
                                                    Float breakpoint, Long userCount,
                                                    Double coursesNeeded) implements Serializable, LongIdentifiable, DtoWrapper<ParallelWpsNeededForCarouselOption, ParallelWpsNeededForCarouselOptionDto, Long> {
  @Override
  public Long getId() {
    return carouselOptionId;
  }

  @Override
  public ParallelWpsNeededForCarouselOptionDto unWrapDto() {
    return this;
  }
}