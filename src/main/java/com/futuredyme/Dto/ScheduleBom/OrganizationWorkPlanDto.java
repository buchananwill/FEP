package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.EntityViews.Party.OrganizationWorkPlan;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * DTO for {@link com.futuredyme.EntityViews.Party.OrganizationWorkPlan}
 */
public record OrganizationWorkPlanDto(Long id, @Size(max = 255) String name, Long workSchemaNodeId,
                                      Long typeId) implements Serializable, DtoWrapper<OrganizationWorkPlan, OrganizationWorkPlanDto, Long> {
    @Override
    public OrganizationWorkPlanDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id;
    }
}