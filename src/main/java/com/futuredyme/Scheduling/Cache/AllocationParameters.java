package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Scheduling.Build.Jank.WorkTaskTypeBandwidthLimitSource;

public interface AllocationParameters extends WorkTaskTypeBandwidthLimitSource {

    TimetableQuery getTimetableQuery();
}
