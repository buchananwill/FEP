package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;

import java.util.Set;

public enum ClassificationType {
    WORK_TASK_TYPE_TO_ASSET,
    WORK_TASK_TYPE_TO_PARTY,
    PARTY_TO_WORK_TASK_TYPE,
    ASSET_TO_WORK_TASK_TYPE

}

