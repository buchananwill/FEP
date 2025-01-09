package com.futuredyme.EntityViews;

import java.util.function.Function;

public class GenericRoleSuitabilityItem implements ResourceRoleSuitability {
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

    public static <T> Function<ResourceRoleSuitabilityWithoutIndex, GenericRoleSuitabilityItem> getFactoryFunction(Function<Long, Integer> workTaskTypeIdToZeroIndexed) {
        return suitability -> new GenericRoleSuitabilityItem(
                suitability.getBaseResourceId(),
                suitability.getResourceRequirementItemId(),
                suitability.getWorkTypeId(),
                suitability.getRoleTypeId(),
                workTaskTypeIdToZeroIndexed.apply(suitability.getWorkTypeId())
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
    public Long getWorkTypeId() {
        return workTaskTypeId;
    }

    @Override
    public Long getRoleTypeId() {
        return roleTypeId;
    }

    @Override
    public Integer getWorkTypeIndex() {
        return workTaskTypeIndex;
    }
}
