package com.futuredyme.Entities.Roles;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;

import java.util.List;
import java.util.Map;

public interface ResourceWithAvailability<T> extends LongIdentifiable {
    List<? extends RoleAvailability<T>> getRoleAvailabilities(ResourceRequirementItemWithClassification<T> requirementItemWithClassification);

    List<? extends RoleAvailability<T>> getRoleAvailabilities();
}
