package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexDto;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public interface SchedulingWorkProjectSeriesCache {

    Integer getPartyClassificationIndex(Integer index);

    Integer getAssetClassificationIndex(Integer index);

    void addEntry(@NotNull WorkProjectSeriesFactory workProjectSeriesFactory);

    void removeCycleSubspanGroupFromSeries(CycleSubspanGroupIndexDto cycleSubSpanGroup, WorkProjectSeriesFactory workProjectSeries);

    boolean addCycleSubspanGroupToSeries(CycleSubspanGroupIndexDto cycleSubSpanGroup, WorkProjectSeriesFactory workProjectSeries);

    Set<WorkProjectSeriesFactory> getWorkProjectSeriesSet();

    WorkTaskTypeConcurrencySnapshot<Party> getPartySnapshot();

    WorkTaskTypeConcurrencySnapshot<Asset> getAssetSnapshot();

    ResourceFlowQueryInterface getCurrentWorkTaskLoadByWorkTaskTypeIndex(CycleSubspanGroupIndexDto cycleSubspanGroup);

    AuctionHouseStateChunked getStateChunked();

    WorkTaskTypeAreaIndexDto getWorkTaskTypeIndexDto(int workTaskTypeIndex);

    WorkTaskTypeAreaIndexDto getWorkTaskTypeIndexDto(Long id);
}
