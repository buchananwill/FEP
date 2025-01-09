package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Entities.Time.CycleSubspan;

import java.util.Set;

public interface WorkTaskTypeGraphComponent {

    Set<WorkType> getWorkTaskTypes();

    int getTotalCycleSubspanCapacity();

    int getCapacity(CycleSubspan cycleSubspan);
}
