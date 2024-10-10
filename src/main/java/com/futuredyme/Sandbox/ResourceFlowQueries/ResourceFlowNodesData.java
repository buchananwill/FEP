package com.futuredyme.Sandbox.ResourceFlowQueries;

import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;

import java.util.List;

public record ResourceFlowNodesData(
        List<RelevantProviderRoleSuitability> providerRoleSuitabilities,
        List<IndividualClassificationsOnProviderRoleSuitability> resourceRequirementItems
) {
}
