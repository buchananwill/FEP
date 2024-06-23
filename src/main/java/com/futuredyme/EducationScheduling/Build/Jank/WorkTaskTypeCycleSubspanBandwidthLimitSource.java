package com.futuredyme.EducationScheduling.Build.Jank;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;

public interface WorkTaskTypeCycleSubspanBandwidthLimitSource extends WorkTaskTypeBandwidthLimitSource{
    int getCycleSubspanBandwidthLimit(WorkTaskType workTaskType, CycleSubspan cycleSubspan);
}
