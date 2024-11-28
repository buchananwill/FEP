package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.DataStructures.AuctionHouseStateShort;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Scheduling.Build.Tasks.ResourceClassificationType;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexDto;
import com.futuredyme.EntityViews.time.CycleSubspanIndexDto;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.futuredyme.DataStructures.AuctionHouseStateShort.indexExceedsShortRange;

public class WorkTaskTypeClassificationBasedCache implements SchedulingWorkProjectSeriesCache {

    private static final Logger logger = LoggerFactory.getLogger(WorkTaskTypeClassificationBasedCache.class);

    private final BandwidthClassificationGraphManager<Party> partyClassificationManager;
    private final BandwidthClassificationGraphManager<Asset> assetClassificationManager;
    // TODO Make this final and re-work the modular schedule builder.
    @Getter
    private AuctionHouseStateShort liveStateForClassification = null;
    private AuctionHouseStateShort liveStateForIndividualWorkTaskTypes = null;

    // TODO Schedule_BOM
    private WorkTaskTypeAreaIndexDto[] workTaskTypeArray;
    // TODO Schedule_BOM
    private ResourceClassificationType classificationType;

    @Setter
    // TODO Schedule_BOM
    private int[] workTaskTypeIndexToPartyClassificationIndexArray = null;
    @Setter
    // TODO Schedule_BOM
    private int[] workTaskTypeIndexToAssetClassificationIndexArray = null;
    private Map<Long, WorkTaskTypeAreaIndexDto> longWorkTaskTypeAreaIndexDtoMap = new HashMap<>();

    public WorkTaskTypeClassificationBasedCache() {
        partyClassificationManager = new BandwidthClassificationGraphManager<>(this::getPartyClassificationIndex);
        assetClassificationManager = new BandwidthClassificationGraphManager<>(this::getAssetClassificationIndex);
    }

    @Override
    public Integer getPartyClassificationIndex(Integer index) {
        return getClassificationForWorkTaskTypeIndex(index, workTaskTypeIndexToPartyClassificationIndexArray);
    }

    @Override
    public Integer getAssetClassificationIndex(Integer index) {
        return getClassificationForWorkTaskTypeIndex(index, workTaskTypeIndexToAssetClassificationIndexArray);
    }

    @Override
    public void addEntry(@NotNull WorkProjectSeriesFactory workProjectSeries) {
        propagateToManagers(manager -> manager.addEntry(workProjectSeries));
    }

    private void propagateToManagers(Consumer<BandwidthClassificationGraphManager<?>> consumer) {
        consumer.accept(partyClassificationManager);
        consumer.accept(assetClassificationManager);
    }

    @Override
    public void removeCycleSubspanGroupFromSeries(CycleSubspanGroupIndexDto cycleSubSpanGroup, WorkProjectSeriesFactory workProjectSeriesFactory) {
        boolean stateChange = workProjectSeriesFactory.removeAllocation(cycleSubSpanGroup);
        if (stateChange) {
            propagateToManagers(manager -> manager.removeSeriesClassificationFromCache(workProjectSeriesFactory));
            updateAllCache(cycleSubSpanGroup, integer -> integer - 1, workProjectSeriesFactory);
        } else {
            logger.warn("No removal, so no propagation.");
        }
    }

    @Override
    public boolean addCycleSubspanGroupToSeries(CycleSubspanGroupIndexDto cycleSubSpanGroup, WorkProjectSeriesFactory workProjectSeriesFactory) {
        boolean stateChange = workProjectSeriesFactory.addAllocation(cycleSubSpanGroup);
        if (stateChange) {
            propagateToManagers(manager -> manager.addCycleSubspanGroupToSeries(workProjectSeriesFactory));
            updateAllCache(cycleSubSpanGroup, integer -> integer + 1, workProjectSeriesFactory);
        } else {
            logger.info("No addition, so no propagation.");
        }
        return stateChange;
    }

    @Override
    public Set<WorkProjectSeriesFactory> getWorkProjectSeriesSet() {
        return partyClassificationManager.getWorkProjectSeriesSet();
    }

    @Override
    public WorkTaskTypeConcurrencySnapshot<Party> getPartySnapshot() {
        return partyClassificationManager.getCurrentSnapshot();
    }

    @Override
    public WorkTaskTypeConcurrencySnapshot<Asset> getAssetSnapshot() {
        return assetClassificationManager.getCurrentSnapshot();
    }

    /**
     * Returns a new modifiable map of the current workload.
     */
    @Override
    public ResourceFlowQueryInterface getCurrentWorkTaskLoadByWorkTaskTypeIndex(CycleSubspanGroupIndexDto cycleSubspanGroup) {
        int[] responseArray = new int[workTaskTypeArray.length];
        List<Integer> indexCollection = Arrays.stream(workTaskTypeArray).map(WorkTaskTypeAreaIndexDto::getZeroIndexed).toList();
        cycleSubspanGroup.getCycleSubspanIndexIntSetZeroIndexed()
                .forEach(cycleSubspan -> {
                    for (int i = 0, workTaskTypeArrayLength = workTaskTypeArray.length; i < workTaskTypeArrayLength; i++) {
                        WorkTaskTypeAreaIndexDto workTaskType = workTaskTypeArray[i];
                        if (workTaskType != null) {
                                        int alternativeValue = liveStateForIndividualWorkTaskTypes.get(cycleSubspan.shortValue(), (short) workTaskType.getZeroIndexed());
                            responseArray[i] = Math.max(alternativeValue, responseArray[i]);

                        }
                    }

                });
        return new ResourceFlowQueryInterface() {
            @Override
            public int getLoad(int index) {
                return responseArray[index];
            }

            @Override
            public Collection<Integer> getNonZeroWorkTaskTypeIndexCollection() {
                return indexCollection;
            }
        };
    }

    @Override
    public AuctionHouseStateChunked getStateChunked() {
        return liveStateForClassification.getChunkedCache();
    }

    @Override
    public WorkTaskTypeAreaIndexDto getWorkTaskTypeIndexDto(int workTaskTypeIndex) {
        return workTaskTypeArray[workTaskTypeIndex];
    }

    @Override
    public WorkTaskTypeAreaIndexDto getWorkTaskTypeIndexDto(Long id) {
        return longWorkTaskTypeAreaIndexDtoMap.get(id);
    }

    private void updateAllCache(CycleSubspanGroupIndexDto cycleSubSpanGroup, Function<Integer, Integer> integerFunction, WorkProjectSeriesFactory workTaskTypeworkProjectSeriesFactory) {
        boolean increment = integerFunction.apply(0) > 0;
        int taskTypeClassificationIndex = classificationType.equals(ResourceClassificationType.ASSET) ? workTaskTypeworkProjectSeriesFactory.getAssetClassificationZeroIndex() : workTaskTypeworkProjectSeriesFactory.getProviderClassificationZeroIndex();
        if (indexExceedsShortRange(taskTypeClassificationIndex))
            throw new IllegalArgumentException("TaskTypeIndex out of range");
        short workTaskTypeIndex = (short) workTaskTypeworkProjectSeriesFactory.getWorkTaskTypeZeroIndex();

        cycleSubSpanGroup.getCycleSubspanIndexIntSetZeroIndexed().forEach(cs -> {
                    short workerIndex = cs.shortValue();
                    if (increment) {
                        liveStateForClassification.incrementAndGet(workerIndex, (short) taskTypeClassificationIndex);
                        liveStateForIndividualWorkTaskTypes.incrementAndGet(workerIndex, workTaskTypeIndex);
                    } else {
                        liveStateForClassification.decrementAndGet(workerIndex, (short) taskTypeClassificationIndex);
                        liveStateForIndividualWorkTaskTypes.decrementAndGet(workerIndex, workTaskTypeIndex);
                    }
                }
        );
    }

    private int getClassificationForWorkTaskTypeIndex(Integer index, int[] classificationArray) {
        if (classificationArray == null) return -1;
        if (index >= classificationArray.length) return -1;
        return classificationArray[index];
    }

    public void setLiveStateForClassification(AuctionHouseStateShort liveState, ResourceClassificationType classificationType) {
        this.liveStateForClassification = liveState;
        this.classificationType = classificationType;
    }

    public void setLiveStateForIndividualWorkTaskTypes(List<WorkTaskTypeAreaIndexDto> workTaskTypeAreaIndexDtos, List<CycleSubspanIndexDto> cycleSubspanIndexDtoList) {
        int maxWorkTaskTypeIndex = workTaskTypeAreaIndexDtos.size();
        if (maxWorkTaskTypeIndex > 0xFFFFL) throw new IllegalArgumentException("Task type count exceeded permitted amount. Limited to short range (~32k) for performance reasons.");
        int size = cycleSubspanIndexDtoList.size();
        if (size > 0xFFFFL) throw new IllegalArgumentException("CycleSubspan count exceeded permitted amount. Limited to short range (~32k) for performance reasons.");
        this.liveStateForIndividualWorkTaskTypes = new AuctionHouseStateShort(Integer.valueOf(size).shortValue(), Integer.valueOf(maxWorkTaskTypeIndex).shortValue());
        this.workTaskTypeArray = new WorkTaskTypeAreaIndexDto[maxWorkTaskTypeIndex];
        this.workTaskTypeIndexToAssetClassificationIndexArray = new int[maxWorkTaskTypeIndex];
        this.workTaskTypeIndexToPartyClassificationIndexArray = new int[maxWorkTaskTypeIndex];
        workTaskTypeAreaIndexDtos.forEach(this::addWorkTaskTypeToArray);
//        longWorkTaskTypeAreaIndexDtoMap = MappingFunctions.mapIdsToEntities(workTaskTypeAreaIndexDtos);
    }

    private void addWorkTaskTypeToArray(@NotNull WorkTaskTypeAreaIndexDto workTaskTypeAreaIndexDto) {

        int taskTypeIndex = workTaskTypeAreaIndexDto.getZeroIndexed();
        short workTaskTypeIndex = (short) taskTypeIndex;
        longWorkTaskTypeAreaIndexDtoMap.put(workTaskTypeAreaIndexDto.getId(), workTaskTypeAreaIndexDto);
        if (workTaskTypeArray[workTaskTypeIndex] == null) {
            workTaskTypeArray[workTaskTypeIndex] = workTaskTypeAreaIndexDto;
            workTaskTypeIndexToPartyClassificationIndexArray[taskTypeIndex] = workTaskTypeAreaIndexDto.getProviderClassificationZeroIndex();
            workTaskTypeIndexToAssetClassificationIndexArray[taskTypeIndex] = workTaskTypeAreaIndexDto.getAssetClassificationZeroIndex();
        }
    }

    public Collection<Long> getWorkTaskTypeIdList() {
        return longWorkTaskTypeAreaIndexDtoMap.keySet();
    }
}
