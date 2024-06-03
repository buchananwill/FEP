package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

import java.util.function.Function;

interface CurriedNamedRoleType<BaseEntity, RoleSuitabilityEntity> extends Function<BaseEntity, Function<WorkTaskType, RoleSuitabilityEntity>> {
}
