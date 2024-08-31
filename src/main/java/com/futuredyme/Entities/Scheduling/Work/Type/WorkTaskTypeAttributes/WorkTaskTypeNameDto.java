package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Entities.Interfaces.Identifiable;

import java.io.Serializable;

/**
 * DTO for {@link WorkTaskTypeName}
 */
public record WorkTaskTypeNameDto(Long id, String name) implements Serializable, Identifiable<Long> {
    public static WorkTaskTypeNameDto extract(WorkTaskTypeName workTaskTypeName) {
        return new WorkTaskTypeNameDto(workTaskTypeName.getId(), workTaskTypeName.getName());
    }

    @Override
    public Long getId() {
        return id();
    }
}