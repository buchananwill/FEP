package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;

public interface SchedulingWorkProjectSeriesCache {
    void addEntry(@NotNull WorkProjectSeries workProjectSeries);

    void removeCycleSubspanGroupFromSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries);

    boolean addCycleSubspanGroupToSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries);

    Set<WorkProjectSeries> getWorkProjectSeriesSet();

    WorkTaskTypeConcurrencySnapshot<Party> getPartySnapshot();

    WorkTaskTypeConcurrencySnapshot<Asset> getAssetSnapshot();

    Set<Classification<WorkTaskType, Party, Set<ResourceRequirementItem>>> getAllPartyClassifications();

    Map<WorkTaskType, Integer> getCurrentWorkTaskLoad(CycleSubspanGroup cycleSubspanGroup);
}
