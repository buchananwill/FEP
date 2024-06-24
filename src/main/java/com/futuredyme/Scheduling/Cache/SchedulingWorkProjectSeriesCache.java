package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.stream.Stream;

public interface SchedulingWorkProjectSeriesCache {
    void addEntry(@NotNull WorkProjectSeries workProjectSeries);

    void removeCycleSubspanGroupFromSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries);

    boolean addCycleSubspanGroupToSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries);

    Stream<WorkProjectSeries> stream();

    Set<WorkProjectSeries> getWorkProjectSeriesSet();

    WorkTaskTypeConcurrencySnapshot getSnapshot();

    Set<WorkTaskTypeBandwidthClassification> getAllClassifications();
}
