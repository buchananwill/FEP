package com.futuredyme.Dto;

import com.futuredyme.Entities.Public.Tenancy;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * DTO for {@link Tenancy}
 */
public record TenancyDto(Long id, @Size(max = 63) String schemaName, Boolean active,
                         String email) implements Serializable {
}