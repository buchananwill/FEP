package com.futuredyme.EducationScheduling.Cache;

import com.futuredyme.EducationScheduling.Cycle.CycleFactoryRegistry;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesCache;

public interface AllocationLiveData {
    WorkProjectSeriesCache getWorkProjectSeriesCache();

    CycleFactoryRegistry getFactoryRegistry();
}
