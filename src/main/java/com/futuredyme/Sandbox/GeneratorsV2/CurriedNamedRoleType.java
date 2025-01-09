package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;

import java.util.function.Function;

interface CurriedNamedRoleType<BaseEntity, RoleSuitabilityEntity> extends Function<BaseEntity, Function<WorkType, RoleSuitabilityEntity>> {
}
