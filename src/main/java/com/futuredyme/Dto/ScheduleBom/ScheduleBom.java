package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.Scheduling.Cache.ScheduleBuildConstraintsCache;
import lombok.Getter;

@Getter
public class ScheduleBom {

    private final CycleData cycleData;
    private final ScheduleBuildConstraintsCache providerRoleData;
    private final ScheduleBuildConstraintsCache assetRoleData;
    private final WorkPlanData workPlanData;
    private final WorkTaskTypeData workTaskTypeData;

    public ScheduleBom(CycleData cycleData, ScheduleBuildConstraintsCache providerRoleData, ScheduleBuildConstraintsCache assetRoleData, WorkPlanData workPlanData, WorkTaskTypeData workTaskTypeData) {
        this.cycleData = cycleData;
        this.providerRoleData = providerRoleData;
        this.assetRoleData = assetRoleData;
        this.workPlanData = workPlanData;
        this.workTaskTypeData = workTaskTypeData;
    }
}
