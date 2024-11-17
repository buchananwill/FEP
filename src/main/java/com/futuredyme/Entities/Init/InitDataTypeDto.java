package com.futuredyme.Entities.Init;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

/**
 * DTO for {@link InitDataType}
 */
public record InitDataTypeDto(Long id, @NotNull String name) implements Serializable {
}