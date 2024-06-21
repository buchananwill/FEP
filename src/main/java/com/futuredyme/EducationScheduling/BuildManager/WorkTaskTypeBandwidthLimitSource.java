package com.futuredyme.EducationScheduling.BuildManager;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

public interface WorkTaskTypeBandwidthLimitSource {
    int getAbsoluteBandwidthLimit(WorkTaskType workTaskType);
}
