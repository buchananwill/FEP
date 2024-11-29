package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;

public class ScheduleBom {

    private final CycleData cycleData;
    private final GenericRoleData genericRoleData;
    private final WorkPlanData workPlanData;
    private final WorkTaskTypeData workTaskTypeData;

    public ScheduleBom(CycleData cycleData, GenericRoleData genericRoleData, WorkPlanData workPlanData, WorkTaskTypeData workTaskTypeData) {
        this.cycleData = cycleData;
        this.genericRoleData = genericRoleData;
        this.workPlanData = workPlanData;
        this.workTaskTypeData = workTaskTypeData;
    }
}
