package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

/**
 * DTO for {@link InitJsonTemplate}
 */
public record InitJsonTemplateDto(Long id, @NotNull String name, @NotNull String content,
                                  @NotNull InitDataTypeDto dataType) implements Serializable, DtoWrapper<InitJsonTemplate, InitJsonTemplateDto, Long>, LongIdentifiable {
  @Override
  public InitJsonTemplateDto unWrapDto() {
    return this;
  }

  @Override
  public Long getId() {
    return id;
  }
}