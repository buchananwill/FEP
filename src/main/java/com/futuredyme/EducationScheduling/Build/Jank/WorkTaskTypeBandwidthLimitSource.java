package com.futuredyme.EducationScheduling.Build.Jank;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

public interface WorkTaskTypeBandwidthLimitSource {
    int getAbsoluteBandwidthLimit(WorkTaskType workTaskType);
}
