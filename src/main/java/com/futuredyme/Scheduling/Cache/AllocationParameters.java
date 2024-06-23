package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Scheduling.Build.Jank.CourseCache;
import com.futuredyme.Scheduling.Build.Jank.WorkTaskTypeBandwidthLimitSource;

public interface AllocationParameters extends WorkTaskTypeBandwidthLimitSource {
    CourseCache getCoursePresets();

    TimetableQuery getTimetableQuery();
}
