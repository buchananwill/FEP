package com.futuredyme.Entities.Roles.Asset;

import com.futuredyme.Entities.Schedule.Schedule;

import java.util.Set;

public interface ResourceRole {
    Set<Long> getAllowableCycleSubspansIdList();

    Set<Long> getAllocatedCycleSubspansIdList(Schedule schedule);

}
