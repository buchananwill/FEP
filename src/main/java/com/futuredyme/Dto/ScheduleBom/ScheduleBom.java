package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.Scheduling.Cache.ScheduleBuildConstraintsCache;
import lombok.Getter;

@Getter
public class ScheduleBom {

    private final CycleData cycleData;
    private final ScheduleBuildConstraintsCache providerRoleData;
    private final ScheduleBuildConstraintsCache assetRoleData;
    private final WorkPlanData workPlanData;
    private final WorkTypeData workTypeData;

    public ScheduleBom(CycleData cycleData, ScheduleBuildConstraintsCache providerRoleData, ScheduleBuildConstraintsCache assetRoleData, WorkPlanData workPlanData, WorkTypeData workTypeData) {
        this.cycleData = cycleData;
        this.providerRoleData = providerRoleData;
        this.assetRoleData = assetRoleData;
        this.workPlanData = workPlanData;
        this.workTypeData = workTypeData;
    }
}
