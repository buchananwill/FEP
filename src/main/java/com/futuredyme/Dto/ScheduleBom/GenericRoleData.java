package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.EntityViews.GenericResourceRequirementItem;
import com.futuredyme.EntityViews.GenericRoleAvailability;
import com.futuredyme.EntityViews.GenericRoleSuitabilityItem;

public class GenericRoleData<T> {

    private final GenericResourceRequirementItem<T>[] resourceRequirementItems;
    private final GenericRoleSuitabilityItem<T>[] roleSuitabilityItems;
    private final GenericRoleAvailability<T>[] roleAvailabilities;

    public GenericRoleData(GenericResourceRequirementItem<T>[] resourceRequirementItems, GenericRoleSuitabilityItem<T>[] roleSuitabilityItems, GenericRoleAvailability<T>[] roleAvailabilities) {
        this.resourceRequirementItems = resourceRequirementItems;
        this.roleSuitabilityItems = roleSuitabilityItems;
        this.roleAvailabilities = roleAvailabilities;
    }
}
