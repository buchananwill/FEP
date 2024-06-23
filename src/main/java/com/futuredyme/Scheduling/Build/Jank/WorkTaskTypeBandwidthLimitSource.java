package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

public interface WorkTaskTypeBandwidthLimitSource {
    int getAbsoluteBandwidthLimit(WorkTaskType workTaskType);
}
