package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.Identifiable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.io.Serializable;

/**
 * DTO for {@link WorkTypeCategory}
 */
public record WorkTaskTypeNameDto(
        Long id,
        @NotEmpty
        @NotBlank
        String name
) implements Serializable, Identifiable<Long>, DtoWrapper<WorkTypeCategory, WorkTaskTypeNameDto, Long> {
    public static WorkTaskTypeNameDto extract(WorkTypeCategory workTypeCategory) {
        return new WorkTaskTypeNameDto(workTypeCategory.getId(), workTypeCategory.getName());
    }

    @Override
    public Long getId() {
        return id();
    }

}