package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.WorkTypeCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.io.Serializable;

/**
 * DTO for {@link WorkTypeCategory}
 */
public record WorkTypeCategoryDto(
        Long id,
        @NotEmpty
        @NotBlank
        String name
) implements Serializable, LongIdentifiable, DtoWrapper<WorkTypeCategory, WorkTypeCategoryDto, Long> {
    public static WorkTypeCategoryDto extract(WorkTypeCategory workTypeCategory) {
        return new WorkTypeCategoryDto(workTypeCategory.getId(), workTypeCategory.getName());
    }

    @Override
    public Long getId() {
        return id();
    }

}