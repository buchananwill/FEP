package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.DataStructures.AuctionHouseStateShort;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.ResourceClassificationType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.futuredyme.DataStructures.AuctionHouseStateShort.indexExceedsRange;

public class WorkTaskTypeClassificationBasedCache implements SchedulingWorkProjectSeriesCache {

    private static final Logger logger = LoggerFactory.getLogger(WorkTaskTypeClassificationBasedCache.class);

    private final BandwidthClassificationGraphManager<Party> partyClassificationManager;
    private final BandwidthClassificationGraphManager<Asset> assetClassificationManager;
    private final Map<CycleSubspan, Map<WorkTaskType, Integer>> allAllocationsMap = new HashMap<>();
    private final Map<Long, WorkTaskType> indexToWorkTaskTypeMap = new HashMap<>();
    // TODO Make this final and re-work the modular schedule builder.
    @Getter
    private AuctionHouseStateShort liveStateForClassification = null;
    @Setter
    private AuctionHouseStateShort liveStateForIndividualWorkTaskTypes = null;
    private WorkTaskTypeDto[] workTaskTypeArray;
    private ResourceClassificationType classificationType;

    // TODO: inject these!!!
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
        addWorkTaskTypeToArray(workProjectSeries);
        propagateToManagers(manager -> manager.addEntry(workProjectSeries));
    }

    private void addWorkTaskTypeToArray(@NotNull WorkProjectSeries workProjectSeries) {
        WorkTaskTypeDto workTaskType = workProjectSeries.getWorkTaskType().convertToDto();
        Integer taskTypeIndex = Optional.ofNullable(workTaskType.getWorkTaskTypeIndex()).orElseThrow();
        short workTaskTypeIndex = taskTypeIndex.shortValue();

        if (workTaskTypeArray[workTaskTypeIndex] == null) {
            workTaskTypeArray[workTaskTypeIndex] = workTaskType;
            workTaskTypeIndexToPartyClassificationIndexArray[taskTypeIndex] = MappingFunctions.nullToNegativeOne(workTaskType.getPartyClassificationSetId());
            workTaskTypeIndexToAssetClassificationIndexArray[taskTypeIndex] = MappingFunctions.nullToNegativeOne(workTaskType.getAssetClassificationSetId());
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
                        WorkTaskTypeDto workTaskType = workTaskTypeArray[i];
                        if (workTaskType != null) {
                            responseMap.compute(i, (k, v) ->
                                    {
                                        int alternativeValue = liveStateForIndividualWorkTaskTypes.get(cycleSubspan.getIndex(), workTaskType.getWorkTaskTypeIndex().shortValue());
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

    // TODO remove the HashMap all cache after testing the array version.
    private void updateAllCache(CycleSubspanGroup cycleSubSpanGroup, Function<Integer, Integer> integerFunction, WorkTaskType workTaskType) {
        boolean increment = integerFunction.apply(0) > 0;
        long taskTypeClassificationIndex = classificationType.equals(ResourceClassificationType.ASSET) ? workTaskType.getAssetClassificationSetId() : workTaskType.getPartyClassificationSetId();
        if (indexExceedsRange(taskTypeClassificationIndex))
            throw new IllegalArgumentException("TaskTypeIndex out of range");
        short workTaskTypeIndex = workTaskType.getWorkTaskTypeIndexShort();

        cycleSubSpanGroup.getCycleSubSpans().forEach(cs -> {
//            Map<WorkTaskType, Integer> workTaskTypeIntegerMap = allAllocationsMap.computeIfAbsent(cs, k -> new HashMap<>());
//                    Integer prevValue = workTaskTypeIntegerMap.computeIfAbsent(workTaskType, k -> 0);
//                    workTaskTypeIntegerMap.put(workTaskType, integerFunction.apply(prevValue));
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

    public void setLiveStateForIndividualWorkTaskTypes(short size, short individualTaskTypesCount) {
        this.liveStateForIndividualWorkTaskTypes = new AuctionHouseStateShort(size, individualTaskTypesCount);
        this.workTaskTypeArray = new WorkTaskTypeDto[individualTaskTypesCount];
    }
}
