package com.futuredyme.EducationScheduling.Cache;

import com.futuredyme.EducationScheduling.BuildManager.CourseCache;
import com.futuredyme.EducationScheduling.BuildManager.WorkTaskTypeBandwidthLimitSource;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;

public interface AllocationParameters extends WorkTaskTypeBandwidthLimitSource {
    CourseCache getCoursePresets();

    TimetableQuery getTimetableQuery();
}
