package com.futuredyme.EducationScheduling.Cache;

import com.futuredyme.EducationScheduling.BuildManager.CourseCache;
import com.futuredyme.EducationScheduling.BuildManager.WorkProjectSeriesSchemaBandwidthLimitSource;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;

public interface AllocationParameters extends WorkProjectSeriesSchemaBandwidthLimitSource {
    CourseCache getCoursePresets();

    TimetableQuery getTimetableQuery();
}
