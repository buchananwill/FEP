package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.EntityViews.WorkTypeAreaRankDto;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTypeConcurrencySnapshot;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public interface SchedulingLiveState {

    Integer getPartyClassificationIndex(Integer index);

    Integer getAssetClassificationIndex(Integer index);

    void addEntry(@NotNull WorkProjectSeriesFactory workProjectSeriesFactory);

    void removeCycleSubspanGroupFromSeries(CycleSubspanGroupIndexDto cycleSubSpanGroup, WorkProjectSeriesFactory workProjectSeries);

    boolean addCycleSubspanGroupToSeries(CycleSubspanGroupIndexDto cycleSubSpanGroup, WorkProjectSeriesFactory workProjectSeriesFactory);

    Set<WorkProjectSeriesFactory> getFactories();

    WorkTypeConcurrencySnapshot<Party> getPartySnapshot();

    WorkTypeConcurrencySnapshot<Asset> getAssetSnapshot();

    ResourceFlowQueryInterface getCurrentWorkTaskLoadByWorkTypeIndex(CycleSubspanGroupIndexDto cycleSubspanGroup);

    AuctionHouseStateChunked getStateChunked();

    WorkTypeAreaRankDto getWorkTypeAreaRankDto(int workTypeIndex);

    WorkTypeAreaRankDto getWorkTypeAreaRankDto(Long id);
}
