package com.futuredyme.Entities.ui;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.io.Serializable;

/**
 * DTO for {@link UserGuideMarkdown}
 */
public record UserGuideMarkdownDto(
        Long id,
        String htmlId,
        String content,
        Integer blockPosition,
        Integer level
) implements Serializable, DtoWrapper<UserGuideMarkdown, UserGuideMarkdownDto, Long>, LongIdentifiable {
  @Override
  public UserGuideMarkdownDto unWrapDto() {
    return this;
  }

  @Override
  public Long getId() {
    return id;
  }
}