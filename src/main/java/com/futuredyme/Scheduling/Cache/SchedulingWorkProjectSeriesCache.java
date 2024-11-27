package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;

public interface SchedulingWorkProjectSeriesCache {

    Integer getPartyClassificationIndex(Integer index);

    Integer getAssetClassificationIndex(Integer index);

    void addEntry(@NotNull WorkProjectSeriesFactory workProjectSeriesFactory);

    void removeCycleSubspanGroupFromSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries);

    boolean addCycleSubspanGroupToSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries);

    Set<WorkProjectSeries> getWorkProjectSeriesSet();

    WorkTaskTypeConcurrencySnapshot<Party> getPartySnapshot();

    WorkTaskTypeConcurrencySnapshot<Asset> getAssetSnapshot();

    Map<Integer, Integer> getCurrentWorkTaskLoadByWorkTaskTypeIndex(CycleSubspanGroup cycleSubspanGroup);

    AuctionHouseStateChunked getStateChunked();
}
