package com.futuredyme.Dto;

import com.futuredyme.Entities.Init.InitDataType;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

/**
 * DTO for {@link InitDataType}
 */
public record InitDataTypeDto(Long id, @NotNull String name) implements Serializable {
}