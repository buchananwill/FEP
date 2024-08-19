package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import java.io.Serializable;

/**
 * DTO for {@link WorkTaskTypeName}
 */
public record WorkTaskTypeNameDto(Long id, String name) implements Serializable {
    public static WorkTaskTypeNameDto extract(WorkTaskTypeName workTaskTypeName) {
        return new WorkTaskTypeNameDto(workTaskTypeName.getId(), workTaskTypeName.getName());
    }
}