package com.futuredyme.EducationScheduling.Cache;

import com.futuredyme.EducationScheduling.Cycle.CycleFactoryRegistry;
import com.futuredyme.EducationScheduling.Cycle.ServiceProductCycleCache;

public interface AllocationLiveData {
    ServiceProductCycleCache getWorkProjectSeriesCache();

    CycleFactoryRegistry getFactoryRegistry();
}
