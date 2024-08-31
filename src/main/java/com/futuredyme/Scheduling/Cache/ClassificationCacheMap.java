package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Scheduling.DataAnalysis.Classification;

import java.util.Map;
import java.util.Set;

public interface ClassificationCacheMap<T> extends
        Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> {
}
