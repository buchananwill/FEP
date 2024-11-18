package com.futuredyme.Dto;

import com.futuredyme.Entities.Public.Tenancy;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import javax.annotation.Nullable;
import java.io.Serializable;

/**
 * DTO for {@link Tenancy}
 */
@Builder
public record TenancyDto(
        Long id,
        @Nullable @Size(max = 63)
        String schemaName,
        Boolean active,
        String email,
        @Nullable
        Long initJsonTemplateBaseline) implements Serializable {

}