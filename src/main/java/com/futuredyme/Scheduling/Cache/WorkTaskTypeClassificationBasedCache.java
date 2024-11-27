package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.DataStructures.AuctionHouseStateShort;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.ResourceClassificationType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexDto;
import com.futuredyme.EntityViews.time.CycleSubspanIndexDto;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.futuredyme.DataStructures.AuctionHouseStateShort.indexExceedsRange;

public class WorkTaskTypeClassificationBasedCache implements SchedulingWorkProjectSeriesCache {

    private static final Logger logger = LoggerFactory.getLogger(WorkTaskTypeClassificationBasedCache.class);

    private final BandwidthClassificationGraphManager<Party> partyClassificationManager;
    private final BandwidthClassificationGraphManager<Asset> assetClassificationManager;
    // TODO Make this final and re-work the modular schedule builder.
    @Getter
    private AuctionHouseStateShort liveStateForClassification = null;
    private AuctionHouseStateShort liveStateForIndividualWorkTaskTypes = null;
    private WorkTaskTypeAreaIndexDto[] workTaskTypeArray;
    private ResourceClassificationType classificationType;

    @Setter
    private int[] workTaskTypeIndexToPartyClassificationIndexArray = null;
    @Setter
    private int[] workTaskTypeIndexToAssetClassificationIndexArray = null;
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

    private int getClassificationForWorkTaskTypeIndex(Integer index, int[] classificationArray) {
        if (classificationArray == null) return -1;
        if (index >= classificationArray.length) return -1;
        return classificationArray[index];
    }

    public void setLiveStateForClassification(AuctionHouseStateShort liveState, ResourceClassificationType classificationType) {
        this.liveStateForClassification = liveState;
        this.classificationType = classificationType;
    }

    @Override
    public void addEntry(@NotNull WorkProjectSeries workProjectSeries) {
        propagateToManagers(manager -> manager.addEntry(workProjectSeries));
    }

    private void addWorkTaskTypeToArray(@NotNull WorkTaskTypeAreaIndexDto workTaskTypeAreaIndexDto) {

        Integer taskTypeIndex = workTaskTypeAreaIndexDto.workTaskTypeIndex();
        short workTaskTypeIndex = taskTypeIndex.shortValue();

        if (workTaskTypeArray[workTaskTypeIndex] == null) {
            workTaskTypeArray[workTaskTypeIndex] = workTaskTypeAreaIndexDto;
            workTaskTypeIndexToPartyClassificationIndexArray[taskTypeIndex] = MappingFunctions.nullToNegativeOne(workTaskTypeAreaIndexDto.providerClassificationSetId());
            workTaskTypeIndexToAssetClassificationIndexArray[taskTypeIndex] = MappingFunctions.nullToNegativeOne(workTaskTypeAreaIndexDto.assetClassificationSetId());
        }
    }

    private void propagateToManagers(Consumer<BandwidthClassificationGraphManager<?>> consumer) {
        consumer.accept(partyClassificationManager);
        consumer.accept(assetClassificationManager);
    }

    @Override
    public void removeCycleSubspanGroupFromSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.removeWorkTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            propagateToManagers(manager -> manager.removeSeriesClassificationFromCache(workProjectSeries));
            updateAllCache(cycleSubSpanGroup, integer -> integer - 1, workProjectSeries.getWorkTaskType());
        } else {
            logger.warn("No removal, so no propagation.");
        }
    }

    @Override
    public boolean addCycleSubspanGroupToSeries(CycleSubspanGroup cycleSubSpanGroup, WorkProjectSeries workProjectSeries) {
        boolean stateChange = workProjectSeries.addWorkTaskSeries(cycleSubSpanGroup);
        if (stateChange) {
            propagateToManagers(manager -> manager.addCycleSubspanGroupToSeries(workProjectSeries));
            updateAllCache(cycleSubSpanGroup, integer -> integer + 1, workProjectSeries.getWorkTaskType());
        } else {
            logger.info("No addition, so no propagation.");
        }
        return stateChange;
    }

    @Override
    public Set<WorkProjectSeries> getWorkProjectSeriesSet() {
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

    @Override
    public Map<Integer, Integer> getCurrentWorkTaskLoadByWorkTaskTypeIndex(CycleSubspanGroup cycleSubspanGroup) {
        Map<Integer, Integer> responseMap = new HashMap<>();
        cycleSubspanGroup.getCycleSubSpans()
                .forEach(cycleSubspan -> {
                    for (int i = 0, workTaskTypeArrayLength = workTaskTypeArray.length; i < workTaskTypeArrayLength; i++) {
                        WorkTaskTypeAreaIndexDto workTaskType = workTaskTypeArray[i];
                        if (workTaskType != null) {
                            responseMap.compute(i, (k, v) ->
                                    {
                                        int alternativeValue = liveStateForIndividualWorkTaskTypes.get(cycleSubspan.getIndex(), workTaskType.workTaskTypeIndex().shortValue());
                                        return v == null ? alternativeValue : Math.max(alternativeValue, v);
                                    }
                            );
                        }
                    }

                });
        return responseMap;
    }

    @Override
    public AuctionHouseStateChunked getStateChunked() {
        return liveStateForClassification.getChunkedCache();
    }


    private void updateAllCache(CycleSubspanGroup cycleSubSpanGroup, Function<Integer, Integer> integerFunction, WorkTaskType workTaskType) {
        boolean increment = integerFunction.apply(0) > 0;
        long taskTypeClassificationIndex = classificationType.equals(ResourceClassificationType.ASSET) ? workTaskType.getAssetClassificationSetId() : workTaskType.getPartyClassificationSetId();
        if (indexExceedsRange(taskTypeClassificationIndex))
            throw new IllegalArgumentException("TaskTypeIndex out of range");
        short workTaskTypeIndex = workTaskType.getWorkTaskTypeIndexShort();

        cycleSubSpanGroup.getCycleSubSpans().forEach(cs -> {
                    short workerIndex = cs.getIndex();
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

    public void setLiveStateForIndividualWorkTaskTypes(List<WorkTaskTypeAreaIndexDto> workTaskTypeAreaIndexDtos, List<CycleSubspanIndexDto> cycleSubspanIndexDtoList) {
        int maxWorkTaskTypeIndex = workTaskTypeAreaIndexDtos.size();
        if (maxWorkTaskTypeIndex > 0xFFFFL) throw new IllegalArgumentException("Task type count exceeded permitted amount. Limited to short range (~32k) for performance reasons.");
        int size = cycleSubspanIndexDtoList.size();
        if (size > 0xFFFFL) throw new IllegalArgumentException("CycleSubspan count exceeded permitted amount. Limited to short range (~32k) for performance reasons.");
        this.liveStateForIndividualWorkTaskTypes = new AuctionHouseStateShort(Integer.valueOf(size).shortValue(), Integer.valueOf(maxWorkTaskTypeIndex).shortValue());
        this.workTaskTypeArray = new WorkTaskTypeAreaIndexDto[maxWorkTaskTypeIndex];
        workTaskTypeAreaIndexDtos.forEach(this::addWorkTaskTypeToArray);
    }
}
