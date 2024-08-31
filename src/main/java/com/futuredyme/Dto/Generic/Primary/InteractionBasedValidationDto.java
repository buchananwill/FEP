package com.futuredyme.Dto.Generic.Primary;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Dto.ValidationTypeDto;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link InteractionBasedValidation}
 */
@GenerateZodSchema
public class InteractionBasedValidationDto extends ValidationTypeDto implements Serializable, DtoWrapper<InteractionBasedValidation, InteractionBasedValidationDto, Long> {


    public InteractionBasedValidationDto(Long id, String name) {
        super(id, name);
    }

    @JsonIgnore
    public String getName() {
        return name();
    }

    @JsonIgnore
    public Long getId() {
        return id();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        InteractionBasedValidationDto entity = (InteractionBasedValidationDto) o;
        return Objects.equals(this.getName(), entity.getName()) &&
                Objects.equals(this.getId(), entity.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getId());
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "name = " + getName() + ", " +
                "id = " + getId() + ")";
    }

    @Override
    public InteractionBasedValidationDto unWrapDto() {
        return this;
    }
}