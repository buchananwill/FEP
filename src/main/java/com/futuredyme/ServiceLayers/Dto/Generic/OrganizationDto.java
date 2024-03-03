package com.futuredyme.ServiceLayers.Dto.Generic;

import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Party.OrganizationType;
import com.futuredyme.ServiceLayers.Dto.Interfaces.NodeDtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link Organization}
 */
@GenerateZodSchema
public class OrganizationDto implements Serializable, NodeDtoWrapper<Organization, OrganizationDto> {
    private final Long id;
    private final String name;
    private final OrganizationTypeDto organizationType;

    @Override
    public OrganizationDto unWrapNode() {
        return this;
    }

    public OrganizationDto(Long id, String name, OrganizationTypeDto organizationType) {
        this.id = id;
        this.name = name;
        this.organizationType = organizationType;
    }

    public static OrganizationDto extract(Organization organization) {
        OrganizationType organizationType = organization.getOrganizationType();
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

    public OrganizationTypeDto getOrganizationType() {
        return organizationType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrganizationDto entity = (OrganizationDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.organizationType, entity.organizationType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, organizationType);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "getId = " + id + ", " +
                "name = " + name + ", " +
                "organizationType = " + organizationType + ")";
    }
}