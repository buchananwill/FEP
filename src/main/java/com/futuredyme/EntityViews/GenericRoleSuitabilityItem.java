package com.futuredyme.EntityViews;

import java.util.function.Function;

public class GenericRoleSuitabilityItem implements ResourceRoleSuitability {
    private final Long baseResourceId;
    private final Long resourceRequirementItemId;
    private final Long workTypeId;
    private final Long roleTypeId;
    private final Integer workTypeIndex;

    public GenericRoleSuitabilityItem(Long baseResourceId, Long resourceRequirementItemId, Long workTypeId, Long roleTypeId, Integer workTypeIndex) {
        this.baseResourceId = baseResourceId;
        this.resourceRequirementItemId = resourceRequirementItemId;
        this.workTypeId = workTypeId;
        this.roleTypeId = roleTypeId;
        this.workTypeIndex = workTypeIndex;
    }

    public static <T> Function<ResourceRoleSuitabilityWithoutIndex, GenericRoleSuitabilityItem> getFactoryFunction(Function<Long, Integer> workTypeIdToZeroIndexed) {
        return suitability -> new GenericRoleSuitabilityItem(
                suitability.getBaseResourceId(),
                suitability.getResourceRequirementItemId(),
                suitability.getWorkTypeId(),
                suitability.getRoleTypeId(),
                workTypeIdToZeroIndexed.apply(suitability.getWorkTypeId())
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
        return workTypeId;
    }

    @Override
    public Long getRoleTypeId() {
        return roleTypeId;
    }

    @Override
    public Integer getWorkTypeIndex() {
        return workTypeIndex;
    }
}
