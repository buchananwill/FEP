package com.futuredyme.ServiceLayers.V2.ResourceFlowQueries;

import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;

import java.util.List;

public record ResourceFlowNodesData<T>(
        List<? extends ResourceRoleSuitability<T>> resourceRoleSuitabilities,
        List<? extends ResourceRequirementItemWithClassification<T>> resourceRequirementItems
) {
}
