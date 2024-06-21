package com.futuredyme.EducationScheduling.BuildManager;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;

import java.util.Set;

public interface WorkTaskTypeGraphComponent {

    Set<WorkTaskType> getWorkTaskTypes();

    int getTotalCycleSubspanCapacity();

    int getCapacity(CycleSubspan cycleSubspan);
}
