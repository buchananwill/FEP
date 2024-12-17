package com.futuredyme.Scheduling.Cache;


import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.ScheduleBom.ScheduleBom;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionDto;
import com.futuredyme.EntityViews.WorkTaskTypeAreaRankDto;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class SchedulingContextImpl implements SchedulingContext {

    private final Map<ResourceType, ResourceFlowQueryHandler> resourceFlowQueryHandlerMap;
    private final Map<Long, ParallelWpsNeededForCarouselOptionDto> optionMap;
    private final Map<Long, WorkProjectSeriesSchemaDto> schemaDtoMap;

    private final SchedulingLiveState schedulingLiveState;
    @Getter
    private final ScheduleBom scheduleBom;
    private final TimetableQuery timetableQuery;
    @Getter
    private Auction.AuctionState outcome;

    @Override
    public WorkProjectSeriesSchemaDto getWorkProjectSeriesSchemaDto(Long workProjectSeriesSchemaId) {
        return schemaDtoMap.get(workProjectSeriesSchemaId);
    }

    @Override
    public Set<Long> getWorkProjectSeriesSchemaIdSet() {
        return schemaDtoMap.keySet();
    }

    public SchedulingContextImpl(SchedulingLiveState masterAllocationStateTracker, TimetableQuery timetableQuery, Map<ResourceType, ResourceFlowQueryHandler> resourceFlowQueryHandlerMap, Map<Long, ParallelWpsNeededForCarouselOptionDto> optionMap, Map<Long, WorkProjectSeriesSchemaDto> schemaDtoMap, ScheduleBom scheduleBom) {
        this.resourceFlowQueryHandlerMap = resourceFlowQueryHandlerMap;
        this.optionMap = optionMap;
        this.schemaDtoMap = schemaDtoMap;
        this.schedulingLiveState = masterAllocationStateTracker;
        this.timetableQuery = timetableQuery;
        this.scheduleBom = scheduleBom;
    }

    @Override
    public TimetableQuery getTimetableQuery() {
        return timetableQuery;
    }

    @Override
    public ResourceFlowQueryHandler getResourceFlowQueryHandler(ResourceType resourceType) {
        return resourceFlowQueryHandlerMap.get(resourceType);
    }

    @Override
    public @NotNull Integer getAssetClassificationZeroIndexForWorkTaskTypeIndex(@NotNull Integer workTaskTypeZeroIndex) {
        return schedulingLiveState.getAssetClassificationIndex(workTaskTypeZeroIndex);
    }

    @Override
    public @NotNull Integer getPartyClassificationZeroIndexForWorkTaskTypeIndex(@NotNull Integer workTaskTypeZeroIndex) {
        return schedulingLiveState.getPartyClassificationIndex(workTaskTypeZeroIndex);
    }

    @Override
    public CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto(Long cycleSubspanGroupId) {
        return timetableQuery.getCycleSubspanGroupIndexDto(cycleSubspanGroupId);
    }

    @Override
    public Map<Integer, List<CycleSubspanGroupIndexDto>> getCacheOfSmallerCycleSubspanGroups(Integer cycleSubspanGroupZeroIndex) {
        return timetableQuery.getCacheOfSmallerCycleSubspanGroups(cycleSubspanGroupZeroIndex);
    }

    @Override
    public Integer getProviderRequirementCount(int workTaskTypeZeroIndex) {
        return schedulingLiveState.getWorkTaskTypeAreaRankDto(workTaskTypeZeroIndex).providerRolesRequiredPerTask().intValue();
    }

    @Override
    public WorkTaskTypeAreaRankDto getWorkTaskTypeIndexFromId(Long id) {
        return schedulingLiveState.getWorkTaskTypeAreaRankDto(id);
    }

    @Override
    public int getCarouselOptionCoursesNeeded(Long carouselOptionId) {
        return Optional.ofNullable(optionMap.get(carouselOptionId))
                .map(ParallelWpsNeededForCarouselOptionDto::coursesNeeded)
                .map(Math::ceil)
                .map(Double::longValue)
                .map(Long::intValue)
                .orElse(0);
    }

    @Override
    public SchedulingLiveState getSchedulingLiveState() {
        return schedulingLiveState;
    }

    @Override
    public void setOutcome(Auction.AuctionState auctionState) {
        this.outcome = auctionState;
    }

}
