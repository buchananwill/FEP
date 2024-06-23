package com.futuredyme.EducationScheduling.Cache;

import com.futuredyme.EducationScheduling.Build.Jank.CourseCache;
import com.futuredyme.EducationScheduling.Build.Jank.WorkTaskTypeBandwidthLimitSource;

public interface AllocationParameters extends WorkTaskTypeBandwidthLimitSource {
    CourseCache getCoursePresets();

    TimetableQuery getTimetableQuery();
}
