package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.DataStructures.AuctionHouseStateShort;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryArray;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Dto.ScheduleBom.ScheduleBom;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Scheduling.Build.Tasks.ResourceClassificationType;
import com.futuredyme.EntityViews.WorkTaskTypeAreaRankDto;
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

public class WorkTaskTypeClassificationBasedState implements SchedulingLiveState {

    private static final Logger logger = LoggerFactory.getLogger(WorkTaskTypeClassificationBasedState.class);

    private final BandwidthClassificationGraphManager<Party> partyClassificationManager;
    private final BandwidthClassificationGraphManager<Asset> assetClassificationManager;
    @Getter
    private final ScheduleBom scheduleBom;
    // TODO Make this final and re-work the modular schedule builder.
    @Getter
    private AuctionHouseStateShort liveStateForClassification = null;
    private AuctionHouseStateShort liveStateForIndividualWorkTaskTypes = null;
    private ResourceFlowQueryArray[] cycleSubspanGroupIndexQueryCache = null;
    private final Set<WorkProjectSeriesFactory> factories = new HashSet<>();

    public WorkTaskTypeClassificationBasedState(ScheduleBom scheduleBom) {
        this.scheduleBom = scheduleBom;
        partyClassificationManager = new BandwidthClassificationGraphManager<>(this::getPartyClassificationIndex);
        assetClassificationManager = new BandwidthClassificationGraphManager<>(this::getAssetClassificationIndex);
        initializeLiveState();
    }

    @Override
    public Integer getPartyClassificationIndex(Integer index) {
        return getWorkTaskTypeAreaRankDtos()[index].getProviderClassificationIndex();
    }

    @Override
    public Integer getAssetClassificationIndex(Integer index) {
        return getWorkTaskTypeAreaRankDtos()[index].getAssetClassificationIndex();
    }

    @Override
    public void addEntry(@NotNull WorkProjectSeriesFactory workProjectSeriesFactory) {
        factories.add(workProjectSeriesFactory);
        propagateToManagers(manager -> manager.addEntry(workProjectSeriesFactory));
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
        int csgIndex = cycleSubspanGroup.getZeroIndexed();
        if (cycleSubspanGroupIndexQueryCache[csgIndex]== null) {
        WorkTaskTypeAreaRankDto[] workTaskTypeAreaRankDtos = getWorkTaskTypeAreaRankDtos();
        int[] responseArray = new int[workTaskTypeAreaRankDtos.length];
        BitSet nonZeroIndices = new BitSet();
        cycleSubspanGroup.getCycleSubspanIndexIntSetZeroIndexed()
                .forEach(cycleSubspan -> {
                    for (int i = 0, workTaskTypeArrayLength = workTaskTypeAreaRankDtos.length; i < workTaskTypeArrayLength; i++) {
                        WorkTaskTypeAreaRankDto workTaskType = workTaskTypeAreaRankDtos[i];
                        if (workTaskType != null) {
                                        int alternativeValue = liveStateForIndividualWorkTaskTypes.get(cycleSubspan.shortValue(), (short) workTaskType.getIndex());
                            responseArray[i] = Math.max(alternativeValue, responseArray[i]);
                            nonZeroIndices.set(i, responseArray[i] > 0);
                        }
                    }

                });
        ResourceFlowQueryArray query = new ResourceFlowQueryArray(responseArray, nonZeroIndices.stream());
        cycleSubspanGroupIndexQueryCache[csgIndex] = query;
        }

        return cycleSubspanGroupIndexQueryCache[csgIndex];
    }

    @Override
    public AuctionHouseStateChunked getStateChunked() {
        return liveStateForClassification.getChunkedCache();
    }

    @Override
    public WorkTaskTypeAreaRankDto getWorkTaskTypeAreaRankDto(int workTaskTypeIndex) {
        return getWorkTaskTypeAreaRankDtos()[workTaskTypeIndex];
    }

    @Override
    public WorkTaskTypeAreaRankDto getWorkTaskTypeAreaRankDto(Long id) {
        return scheduleBom.getWorkTaskTypeData().getWorkTaskTypeAreaRankDto(id);
    }

    private void updateAllCache(CycleSubspanGroupIndexDto cycleSubSpanGroup, Function<Integer, Integer> integerFunction, WorkProjectSeriesFactory workTaskTypeworkProjectSeriesFactory) {
        boolean increment = integerFunction.apply(0) > 0;
        cycleSubspanGroupIndexQueryCache[cycleSubSpanGroup.getZeroIndexed()] = null;
        int taskTypeClassificationIndex = getPrimaryResourceClassificationType().equals(ResourceClassificationType.ASSET) ? workTaskTypeworkProjectSeriesFactory.getAssetClassificationZeroIndex() : workTaskTypeworkProjectSeriesFactory.getProviderClassificationZeroIndex();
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

    private ResourceClassificationType getPrimaryResourceClassificationType() {
        return scheduleBom.getWorkTaskTypeData().getPrimaryResourceClassificationType();
    }

    private WorkTaskTypeAreaRankDto[] getWorkTaskTypeAreaRankDtos() {
        return scheduleBom.getWorkTaskTypeData().getWorkTaskTypeAreaRankDtos();
    }

    private void initializeLiveState() {
        int workTaskTypeArrayLength = getWorkTaskTypeAreaRankDtos().length;
        int cycleSubspanArrayLength = this.scheduleBom.getCycleData().getCycleSubspanArrayLength();
        if (workTaskTypeArrayLength > 0xFFFFL) throw new IllegalArgumentException("Task type count exceeded permitted amount. Limited to short range (~32k) for performance reasons.");
        if (cycleSubspanArrayLength > 0xFFFFL) throw new IllegalArgumentException("CycleSubspan count exceeded permitted amount. Limited to short range (~32k) for performance reasons.");
        this.liveStateForIndividualWorkTaskTypes = new AuctionHouseStateShort(Integer.valueOf(cycleSubspanArrayLength).shortValue(), Integer.valueOf(workTaskTypeArrayLength).shortValue());
        int arrayLengthForPrimaryResourceClassificationType = scheduleBom.getWorkTaskTypeData().getArrayLengthForPrimaryResourceClassificationType();
        this.liveStateForClassification = (new AuctionHouseStateShort((short) cycleSubspanArrayLength,(short) arrayLengthForPrimaryResourceClassificationType));
        cycleSubspanGroupIndexQueryCache = new ResourceFlowQueryArray[scheduleBom.getCycleData().getCycleSubspanGroupIndexDtos().length];
    }

    public Collection<Long> getWorkTaskTypeIdList() {
        return scheduleBom.getWorkTaskTypeData().getWorkTaskTypeIdCollection();
    }
}
