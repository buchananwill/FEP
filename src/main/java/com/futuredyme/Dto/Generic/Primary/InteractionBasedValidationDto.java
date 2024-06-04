package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link InteractionBasedValidation}
 */
@GenerateZodSchema
public class InteractionBasedValidationDto implements Serializable, DtoWrapper<InteractionBasedValidation, InteractionBasedValidationDto, Long> {
    private final String name;
    private final Long id;

    public InteractionBasedValidationDto(Long id, String name) {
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
        InteractionBasedValidationDto entity = (InteractionBasedValidationDto) o;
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
    public InteractionBasedValidationDto unWrapDto() {
        return this;
    }
}