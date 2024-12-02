package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.EntityViews.GenericResourceRequirementItem;
import com.futuredyme.EntityViews.GenericRoleAvailability;
import com.futuredyme.EntityViews.GenericRoleSuitabilityItem;

import java.util.HashMap;
import java.util.Map;

public class GenericRoleData {

    private final GenericResourceRequirementItem[][] resourceRequirementItems;
    private final GenericRoleSuitabilityItem[][] roleSuitabilityItems;
    private final GenericRoleAvailability[] roleAvailabilities;
    private final Map<Long, Integer> baseEntityIdToIndexMap = new HashMap<>();

    public GenericRoleData(GenericResourceRequirementItem[][] resourceRequirementItems, GenericRoleSuitabilityItem[][] roleSuitabilityItems, GenericRoleAvailability[] roleAvailabilities) {
        this.resourceRequirementItems = resourceRequirementItems;
        this.roleSuitabilityItems = roleSuitabilityItems;
        this.roleAvailabilities = roleAvailabilities;
    }
}
