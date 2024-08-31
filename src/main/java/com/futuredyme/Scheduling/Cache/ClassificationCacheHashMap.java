package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Scheduling.DataAnalysis.Classification;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ClassificationCacheHashMap<T> extends HashMap<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Map<CycleSubspan, Set<WorkProjectSeries>>> implements ClassificationCacheMap<T> {
    public ClassificationCacheHashMap() {
    }

    public ClassificationCacheHashMap(int initialCapacity) {
        super(initialCapacity);
    }

    public ClassificationCacheHashMap(int initialCapacity, float loadFactor) {
        super(initialCapacity, loadFactor);
    }

    public ClassificationCacheHashMap(Map<? extends Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, ? extends Map<CycleSubspan, Set<WorkProjectSeries>>> m) {
        super(m);
    }
}
