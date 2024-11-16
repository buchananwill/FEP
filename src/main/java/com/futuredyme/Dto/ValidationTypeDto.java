package com.futuredyme.Dto;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.WorkValidationType;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link WorkValidationType}
 */
@GenerateZodSchema
public class ValidationTypeDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 0L;
    private final Long id;
    private final String name;

    /**
     *
     */
    public ValidationTypeDto(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long id() {
        return id;
    }

    public String name() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ValidationTypeDto) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "ValidationTypeDto[" +
                "id=" + id + ", " +
                "name=" + name + ']';
    }

}