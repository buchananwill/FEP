package com.futuredyme.EntityViews;

import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.Entities.Roles.ResourceWithAvailability;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class GenericResourceWithAvailability implements ResourceWithAvailability {
    
    private final Long id;
    private final Collection<? extends RoleAvailability> roleAvailabilities;

    public GenericResourceWithAvailability(Long id, Collection<? extends RoleAvailability> roleAvailabilities) {
        this.id = id;
        this.roleAvailabilities = roleAvailabilities;
    }

    @Override
    public List<? extends RoleAvailability> getRoleAvailabilities(ResourceRequirementItemWithClassification requirementItemWithClassification) {
        Long resourceRoleTypeId = requirementItemWithClassification.getResourceRoleTypeId();
        return roleAvailabilities
                .stream()
                .filter(pra -> pra.getRoleTypeId().equals(resourceRoleTypeId))
                .toList();
    }

    @Override
    public List<RoleAvailability> getRoleAvailabilities() {
        return new ArrayList<>(roleAvailabilities);
    }
    @Override
    public Long getId() {
        return id;
    }

    public static <T> GenericResourceWithAvailability extract(Map.Entry<Long, List<GenericRoleAvailability>> longListEntry) {
        return new GenericResourceWithAvailability(
                longListEntry.getKey(),
                longListEntry.getValue()
        );
    }
}
