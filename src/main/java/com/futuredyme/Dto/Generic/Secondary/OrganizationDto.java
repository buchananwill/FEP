package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeAssignmentDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import org.javatozod.GenerateZodSchema;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;

/**
 * DTO for {@link Organization}
 */
@GenerateZodSchema
public class OrganizationDto implements Serializable, DtoWrapper<Organization, OrganizationDto, Long>, LongIdentifiable {
    private final Long id;
    private final String name;
    private final OrganizationTypeDto type;
    @Nullable

    private final WorkSchemaNodeAssignmentDto workSchemaNodeAssignment;

    @Override
    public OrganizationDto unWrapDto() {
        return this;
    }

    public OrganizationDto(Long id, String name, OrganizationTypeDto type,
                           WorkSchemaNodeAssignmentDto workSchemaNodeAssignment) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.workSchemaNodeAssignment = workSchemaNodeAssignment;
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
                typeDto,
                Optional.ofNullable(organization.getWorkSchemaNodeAssignment()).map(WorkSchemaNodeAssignment::convertToDto).orElse(null)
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

    public WorkSchemaNodeAssignmentDto getWorkSchemaNodeAssignment() {
        return workSchemaNodeAssignment;
    }
}