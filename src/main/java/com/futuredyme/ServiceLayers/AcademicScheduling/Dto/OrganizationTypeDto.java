package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.Party.OrganizationType;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link OrganizationType}
 */
@GenerateZodSchema
public class OrganizationTypeDto implements Serializable {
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
}