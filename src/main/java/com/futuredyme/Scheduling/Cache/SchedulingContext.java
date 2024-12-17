package com.futuredyme.Scheduling.Cache;

import java.util.Set;

public interface SchedulingContext extends SchedulingFramework {

    Set<Long> getWorkProjectSeriesSchemaIdSet();

    SchedulingLiveState getSchedulingLiveState();
}
