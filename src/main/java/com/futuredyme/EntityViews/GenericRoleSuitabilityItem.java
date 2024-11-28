package com.futuredyme.EntityViews;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.Scheduling.Cache.WorkTaskTypeClassificationBasedCache;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;

import java.util.function.Function;

public class GenericRoleSuitabilityItem<T> implements ResourceRoleSuitability<T> {
    private final Long baseResourceId;
    private final Long resourceRequirementItemId;
    private final Long workTaskTypeId;
    private final Long roleTypeId;
    private final Integer workTaskTypeIndex;

    public GenericRoleSuitabilityItem(Long baseResourceId, Long resourceRequirementItemId, Long workTaskTypeId, Long roleTypeId, Integer workTaskTypeIndex) {
        this.baseResourceId = baseResourceId;
        this.resourceRequirementItemId = resourceRequirementItemId;
        this.workTaskTypeId = workTaskTypeId;
        this.roleTypeId = roleTypeId;
        this.workTaskTypeIndex = workTaskTypeIndex;
    }

    public static <T> Function<ResourceRoleSuitabilityWithoutIndex<T>, GenericRoleSuitabilityItem<T>> getFactoryFunction(WorkTaskTypeClassificationBasedCache taskTypeCache) {
        return suitability -> new GenericRoleSuitabilityItem<>(
                suitability.getBaseResourceId(),
                suitability.getResourceRequirementItemId(),
                suitability.getWorkTaskTypeId(),
                suitability.getRoleTypeId(),
                taskTypeCache.getWorkTaskTypeIndexDto(suitability.getWorkTaskTypeId()).getZeroIndexed()
        );
    }

    @Override
    public Long getBaseResourceId() {
        return baseResourceId;
    }

    @Override
    public Long getResourceRequirementItemId() {
        return resourceRequirementItemId;
    }

    @Override
    public Long getWorkTaskTypeId() {
        return workTaskTypeId;
    }

    @Override
    public Long getRoleTypeId() {
        return roleTypeId;
    }

    @Override
    public Integer getWorkTaskTypeIndex() {
        return workTaskTypeIndex;
    }
}
