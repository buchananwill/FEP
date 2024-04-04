package com.futuredyme.ServiceLayers.Dto.Generic.Types;

import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link OrganizationType}
 */
@GenerateZodSchema
public class OrganizationTypeDto implements Serializable, DtoWrapper<OrganizationType, OrganizationTypeDto, Long> {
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