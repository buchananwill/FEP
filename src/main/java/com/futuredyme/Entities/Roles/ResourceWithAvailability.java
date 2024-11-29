package com.futuredyme.Entities.Roles;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;

import java.util.List;

public interface ResourceWithAvailability extends LongIdentifiable {
    List<? extends RoleAvailability> getRoleAvailabilities(ResourceRequirementItemWithClassification requirementItemWithClassification);

    List<? extends RoleAvailability> getRoleAvailabilities();
}
