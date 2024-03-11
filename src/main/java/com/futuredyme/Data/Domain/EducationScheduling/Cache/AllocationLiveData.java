package com.futuredyme.Data.Domain.EducationScheduling.Cache;

import com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools.CycleBoxCache;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactoryRegistry;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.ServiceProductCycleCache;

public interface AllocationLiveData {
    ServiceProductCycleCache getWorkProjectSeriesCache();

    CycleFactoryRegistry getFactoryRegistry();
}
