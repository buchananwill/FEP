package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.DataStructures.AuctionHouseStateShort;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.ResourceClassificationType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    private ResourceClassificationType classificationType;
    public WorkTaskTypeClassificationBasedCache() {
        partyClassificationManager = new BandwidthClassificationGraphManager<>(WorkTaskType::getPartyClassificationSetId);
        assetClassificationManager = new BandwidthClassificationGraphManager<>(WorkTaskType::getAssetClassificationSetId);


    }

    public void setLiveStateForClassification(AuctionHouseStateShort liveState, ResourceClassificationType classificationType) {
        this.liveStateForClassification = liveState;
        this.classificationType = classificationType;
    }

    @Override
    public void addEntry(@NotNull WorkProjectSeries workProjectSeries) {
        indexToWorkTaskTypeMap.computeIfAbsent(workProjectSeries.getWorkTaskType().getId(), k -> workProjectSeries.getWorkTaskType());
        propagateToManagers(manager -> manager.addEntry(workProjectSeries));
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

    // TODO remove the HashMap all cache after testing the array version.
    private void updateAllCache(CycleSubspanGroup cycleSubSpanGroup, Function<Integer, Integer> integerFunction, WorkTaskType workTaskType) {
        boolean increment = integerFunction.apply(0) > 0;

        cycleSubSpanGroup.getCycleSubSpans().forEach(cs -> {

                    Map<WorkTaskType, Integer> workTaskTypeIntegerMap = allAllocationsMap.computeIfAbsent(cs, k -> new HashMap<>());
                    Integer prevValue = workTaskTypeIntegerMap.computeIfAbsent(workTaskType, k -> 0);
                    workTaskTypeIntegerMap.put(workTaskType, integerFunction.apply(prevValue));
                    short workerIndex = cs.getIndex();
                    long taskTypeIndex = classificationType.equals(ResourceClassificationType.ASSET) ? workTaskType.getAssetClassificationSetId() : workTaskType.getPartyClassificationSetId();
                    if (indexExceedsRange(taskTypeIndex)) throw new IllegalArgumentException("TaskTypeIndex out of range");
                    if (increment) {
                        liveStateForClassification.incrementAndGet(workerIndex, (short)taskTypeIndex);
                    } else {
                        liveStateForClassification.decrementAndGet(workerIndex, (short) taskTypeIndex);
                    }
                }
        );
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
    public Map<WorkTaskType, Integer> getCurrentWorkTaskLoad(CycleSubspanGroup cycleSubspanGroup) {
        return cycleSubspanGroup.getCycleSubSpans()
                .stream()
                .map(allAllocationsMap::get)
                .filter(Objects::nonNull)
                .map(Map::entrySet)
                .flatMap(Set::stream)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        Math::max
                ));
    }

    @Override
    public AuctionHouseStateChunked getStateChunked() {
        return liveStateForClassification.getChunkedCache();
    }

}
