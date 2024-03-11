package com.futuredyme.Data.Domain.EducationScheduling.Cache;

import com.futuredyme.Data.Domain.EducationScheduling.BuildManager.CourseCache;
import com.futuredyme.Data.Domain.EducationScheduling.BuildManager.WorkProjectSeriesSchemaBandwidthLimitSource;
import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;

public interface AllocationParameters extends WorkProjectSeriesSchemaBandwidthLimitSource {
    CourseCache getCoursePresets();

    PersonCache getStudentRegistry();

    TimetableQuery getTimetableQuery();
}
