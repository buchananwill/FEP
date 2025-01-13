package com.futuredyme.Scheduling.Cache;


import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.Generic.Secondary.WorkSchemaDto;
import com.futuredyme.Dto.ScheduleBom.ScheduleBom;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Entities.Metrics.BuildMetricExtractorWithScheduleContext;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionDto;
import com.futuredyme.EntityViews.WorkTypeAreaRankDto;
import com.futuredyme.Scheduling.Build.Boxes.BoxSupplier;
import com.futuredyme.Scheduling.Build.Boxes.CycleDomainFactory;
import com.futuredyme.Scheduling.Build.Boxes.HashMapOrganizationBoxCache;
import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.MapTaskSourceBoxCache;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class SchedulingContextImpl implements SchedulingContext {

    private static final Logger log = LoggerFactory.getLogger(SchedulingContextImpl.class);
    private final Map<ResourceType, ResourceFlowQueryHandler> resourceFlowQueryHandlerMap;
    @Getter
    private final BuildMetricExtractorWithScheduleContext buildMetricExtractor;
    @Getter
    private final ScheduleDto scheduleDto;
    private final Map<Long, ParallelWpsNeededForCarouselOptionDto> optionMap;
    private final Map<Long, WorkSchemaDto> schemaDtoMap;
    private final SchedulingLiveState schedulingLiveState;
    @Getter
    private final TaskSourceBoxCache taskSourceBoxCache = new MapTaskSourceBoxCache();
    @Getter
    private final ScheduleBom scheduleBom;
    private final TimetableQuery timetableQuery;
    private final PartyBoxCache partyBoxCache;
    @Getter
    private Auction.AuctionState outcome;
    public SchedulingContextImpl(SchedulingLiveState masterAllocationStateTracker, Map<ResourceType, ResourceFlowQueryHandler> resourceFlowQueryHandlerMap, ScheduleDto scheduleDto, Map<Long, ParallelWpsNeededForCarouselOptionDto> optionMap, Map<Long, WorkSchemaDto> schemaDtoMap, ScheduleBom scheduleBom) {
        this.resourceFlowQueryHandlerMap = resourceFlowQueryHandlerMap;
        this.scheduleDto = scheduleDto;
        this.optionMap = optionMap;
        this.schemaDtoMap = schemaDtoMap;
        this.schedulingLiveState = masterAllocationStateTracker;
        this.timetableQuery = new TimetableQuery(scheduleBom.getCycleData().getCycleSubspanGroupIndexDtos());
        this.scheduleBom = scheduleBom;
        this.partyBoxCache = new HashMapOrganizationBoxCache(new BoxSupplier(new CycleDomainFactory(this.timetableQuery)));
        buildMetricExtractor = new BuildMetricExtractorWithScheduleContext(this);
    }

    @Override
    public Set<Long> getWorkSchemaIdSet() {
        return schemaDtoMap.keySet();
    }

    @Override
    public SchedulingLiveState getSchedulingLiveState() {
        return schedulingLiveState;
    }

    @Override
    public void setOutcome(Auction.AuctionState auctionState) {
        this.outcome = auctionState;
        resourceFlowQueryHandlerMap.values().forEach(handler -> {
            log.info("Number of queries cached: {}", handler.getCacheSize());
        });
    }

    @Override
    public boolean succeeded() {
        return Optional.ofNullable(outcome).map(state -> state.equals(Auction.AuctionState.SUCCESS)).orElse(false);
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
    public @NotNull Integer getAssetClassificationZeroIndexForWorkTypeIndex(@NotNull Integer workTypeZeroIndex) {
        return schedulingLiveState.getAssetClassificationIndex(workTypeZeroIndex);
    }

    @Override
    public @NotNull Integer getPartyClassificationZeroIndexForWorkTypeIndex(@NotNull Integer workTypeZeroIndex) {
        return schedulingLiveState.getPartyClassificationIndex(workTypeZeroIndex);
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
    public Integer getProviderRequirementCount(int workTypeZeroIndex) {
        return schedulingLiveState.getWorkTypeAreaRankDto(workTypeZeroIndex).providerRolesRequiredPerTask().intValue();
    }

    @Override
    public WorkTypeAreaRankDto getWorkTypeIndexFromId(Long id) {
        return schedulingLiveState.getWorkTypeAreaRankDto(id);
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
    public WorkSchemaDto getWorkSchemaDto(Long workSchemaId) {
        return schemaDtoMap.get(workSchemaId);
    }

    @Override
    public PartyBoxCache getPartyBoxCache() {
        return this.partyBoxCache;
    }

}
