package com.futuredyme.ServiceLayers.Dto.Generic.Primary;

import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.ServiceLayers.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link Organization}
 */
@GenerateZodSchema
public class OrganizationDto implements Serializable, DtoWrapper<Organization, OrganizationDto, Long> {
    private final Long id;
    private final String name;
    private final OrganizationTypeDto type;

    @Override
    public OrganizationDto unWrapDto() {
        return this;
    }

    public OrganizationDto(Long id, String name, OrganizationTypeDto type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public static OrganizationDto extract(Organization organization) {
        OrganizationType organizationType = organization.getType();
        OrganizationTypeDto typeDto = null;
        if (organizationType!= null) {
                typeDto = new OrganizationTypeDto(
                        organizationType.getId(), organizationType.getName()
                );

        }

        return new OrganizationDto(
                organization.getId(),
                organization.getName(),
                typeDto
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public OrganizationTypeDto getType() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrganizationDto entity = (OrganizationDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.type, entity.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, type);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "getId = " + id + ", " +
                "name = " + name + ", " +
                "organizationType = " + type + ")";
    }
}