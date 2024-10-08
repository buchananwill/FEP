package com.futuredyme.Sandbox.ResourceFlowQueries;

import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;

import java.util.List;
import java.util.Map;

public record ResourceFlowInputData(
        List<RelevantProviderRoleSuitability> byIdResourceRequirementItemIdIn,
        List<IndividualClassificationsOnProviderRoleSuitability> resourceRequirementItems
) {
}
