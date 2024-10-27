package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.Identifiable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.io.Serializable;

/**
 * DTO for {@link WorkTaskTypeName}
 */
public record WorkTaskTypeNameDto(
        Long id,
        @NotEmpty
        @NotBlank
        String name
) implements Serializable, Identifiable<Long>, DtoWrapper<WorkTaskTypeName, WorkTaskTypeNameDto, Long> {
    public static WorkTaskTypeNameDto extract(WorkTaskTypeName workTaskTypeName) {
        return new WorkTaskTypeNameDto(workTaskTypeName.getId(), workTaskTypeName.getName());
    }

    @Override
    public Long getId() {
        return id();
    }

    @Override
    public WorkTaskTypeNameDto unWrapDto() {
        return this;
    }
}