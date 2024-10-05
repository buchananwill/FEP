package com.futuredyme.Dto.Generic.Types;

import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import lombok.Builder;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link OrganizationType}
 */
@GenerateZodSchema
@Builder
public class OrganizationTypeDto implements Serializable, TypeDto<OrganizationType, OrganizationTypeDto> {
    private final Long id;
    private final String name;

    public OrganizationTypeDto(Long id, String name) {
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
        OrganizationTypeDto entity = (OrganizationTypeDto) o;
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
                "getId = " + id + ")";
    }

    @Override
    public OrganizationTypeDto unWrapDto() {
        return this;
    }

    public static OrganizationTypeDto extract(OrganizationType organizationType) {
        return new OrganizationTypeDto(
                organizationType.getId(),
                organizationType.getName()
        );
    }
}