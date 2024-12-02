package com.futuredyme.EntityViews.Party;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import java.util.List;

public interface ResourceRequirementItemWithoutIndex extends LongIdentifiable {
    @Override
    Long getId();

    List<Long> getBaseEntitySubsetIdList();

    Long getResourceRequirementItemId();

    Long getWorkTaskTypeId();

    Long getResourceRoleTypeId();
}
