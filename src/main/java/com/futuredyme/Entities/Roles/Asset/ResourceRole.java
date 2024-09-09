package com.futuredyme.Entities.Roles.Asset;

import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Time.CycleSubspan;

import java.util.Set;

public interface ResourceRole {
    Set<CycleSubspan> getAllowableCycleSubspans();

    Set<CycleSubspan> getAllocatedCycleSubspans(Schedule schedule);

}
