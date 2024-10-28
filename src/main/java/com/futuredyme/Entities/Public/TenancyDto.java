package com.futuredyme.Entities.Public;

import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link Tenancy}
 */
public record TenancyDto(Long id, @Size(max = 63) String schemaName, Boolean active,
                         UUID userId) implements Serializable {
}