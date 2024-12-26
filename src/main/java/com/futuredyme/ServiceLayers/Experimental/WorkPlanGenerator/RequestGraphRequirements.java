package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

public record RequestGraphRequirements(
        WorkPlanGraphType graphType,
        boolean canUseExistingRoot,
        int leafNodesRequired
) {}