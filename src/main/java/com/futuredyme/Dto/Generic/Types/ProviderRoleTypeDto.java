package com.futuredyme.Dto.Generic.Types;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link ProviderRoleType}
 */
@GenerateZodSchema
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProviderRoleTypeDto implements Serializable, TypeDto<ProviderRoleType, ProviderRoleTypeDto> {
    private final String name;
    private final Long id;

    public ProviderRoleTypeDto(String name, Long id) {
        this.name = name;
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProviderRoleTypeDto entity = (ProviderRoleTypeDto) o;
        return Objects.equals(this.name, entity.name) &&
                Objects.equals(this.id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "name = " + name + ", " +
                "id = " + id + ")";
    }

    @Override
    public ProviderRoleTypeDto unWrapDto() {
        return this;
    }
}