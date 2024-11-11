package com.futuredyme.Dto.Generic.Types;

import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Party.Graph.PartyNodeRelationshipType;
import lombok.Builder;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link PartyNodeRelationshipType}
 */
@GenerateZodSchema
@Builder
public class PartyNodeRelationshipTypeDto implements Serializable, TypeDto<PartyNodeRelationshipType, PartyNodeRelationshipTypeDto> {
    private final Long id;
    private final String name;
    private final Boolean hierarchical;

    public PartyNodeRelationshipTypeDto(Long id,String name,  Boolean hierarchical) {
        this.name = name;
        this.id = id;
        this.hierarchical = hierarchical;
    }

    public String getName() {
        return name;
    }

    public Long getId() {
        return id;
    }

    public Boolean getHierarchical() {
        return hierarchical;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id, hierarchical);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PartyNodeRelationshipTypeDto entity = (PartyNodeRelationshipTypeDto) o;
        return Objects.equals(this.name, entity.name) &&
                Objects.equals(this.id, entity.id) &&
                Objects.equals(this.hierarchical, entity.hierarchical);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "name = " + name + ", " +
                "id = " + id + ", " +
                "hierarchical = " + hierarchical + ")";
    }

    @Override
    public PartyNodeRelationshipTypeDto unWrapDto() {
        return this;
    }
}