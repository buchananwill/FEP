package com.futuredyme.Scheduling.Cache;

import com.futuredyme.DataStructures.AuctionHouseStateChunked;
import com.futuredyme.DataStructures.AuctionHouseStateShort;
import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryArray;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Dto.ScheduleBom.ScheduleBom;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Scheduling.Build.Tasks.ResourceClassificationType;
import com.futuredyme.EntityViews.WorkTypeAreaRankDto;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTypeConcurrencySnapshot;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.futuredyme.DataStructures.AuctionHouseStateShort.indexExceedsShortRange;

public class WorkTypeClassificationBasedState implements SchedulingLiveState {

    private static final Logger logger = LoggerFactory.getLogger(WorkTypeClassificationBasedState.class);

    private final BandwidthClassificationGraphManager<Party> partyClassificationManager;
    private final BandwidthClassificationGraphManager<Asset> assetClassificationManager;
    @Getter
    private final ScheduleBom scheduleBom;
    // TODO Make this final and re-work the modular schedule builder.
    @Getter
    private AuctionHouseStateShort liveStateForClassification = null;
    private AuctionHouseStateShort liveStateForIndividualWorkTypes = null;
    private ResourceFlowQueryArray[] cycleSubspanGroupIndexQueryCache = null;
    private final Set<WorkProjectSeriesFactory> factories = new HashSet<>();

    public WorkTypeClassificationBasedState(ScheduleBom scheduleBom) {
        this.scheduleBom = scheduleBom;
        partyClassificationManager = new BandwidthClassificationGraphManager<>(this::getPartyClassificationIndex);
        assetClassificationManager = new BandwidthClassificationGraphManager<>(this::getAssetClassificationIndex);
        initializeLiveState();
    }

    @Override
    public Integer getPartyClassificationIndex(Integer index) {
        return getWorkTypeAreaRankDtos()[index].getProviderClassificationIndex();
    }

    @Override
    public Integer getAssetClassificationIndex(Integer index) {
        return getWorkTypeAreaRankDtos()[index].getAssetClassificationIndex();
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
    public Set<WorkProjectSeriesFactory> getFactories() {
        return factories;
    }

    @Override
    public WorkTypeConcurrencySnapshot<Party> getPartySnapshot() {
        return partyClassificationManager.getCurrentSnapshot();
    }

    @Override
    public WorkTypeConcurrencySnapshot<Asset> getAssetSnapshot() {
        return assetClassificationManager.getCurrentSnapshot();
    }

    /**
     * Returns a new modifiable map of the current workload.
     */
    @Override
    public ResourceFlowQueryInterface getCurrentWorkTaskLoadByWorkTypeIndex(CycleSubspanGroupIndexDto cycleSubspanGroup) {
        int csgIndex = cycleSubspanGroup.getZeroIndexed();
        if (cycleSubspanGroupIndexQueryCache[csgIndex]== null) {
        WorkTypeAreaRankDto[] workTypeAreaRankDtos = getWorkTypeAreaRankDtos();
        int[] responseArray = new int[workTypeAreaRankDtos.length];
        BitSet nonZeroIndices = new BitSet();
        cycleSubspanGroup.getCycleSubspanIndexIntSetZeroIndexed()
                .forEach(cycleSubspan -> {
                    for (int i = 0, workTypeArrayLength = workTypeAreaRankDtos.length; i < workTypeArrayLength; i++) {
                        WorkTypeAreaRankDto workType = workTypeAreaRankDtos[i];
                        if (workType != null) {
                                        int alternativeValue = liveStateForIndividualWorkTypes.get(cycleSubspan.shortValue(), (short) workType.getIndex());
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
    public WorkTypeAreaRankDto getWorkTypeAreaRankDto(int workTypeIndex) {
        return getWorkTypeAreaRankDtos()[workTypeIndex];
    }

    @Override
    public WorkTypeAreaRankDto getWorkTypeAreaRankDto(Long id) {
        return scheduleBom.getWorkTypeData().getWorkTypeAreaRankDto(id);
    }

    private void updateAllCache(CycleSubspanGroupIndexDto cycleSubSpanGroup, Function<Integer, Integer> integerFunction, WorkProjectSeriesFactory workTypeworkProjectSeriesFactory) {
        boolean increment = integerFunction.apply(0) > 0;
        cycleSubspanGroupIndexQueryCache[cycleSubSpanGroup.getZeroIndexed()] = null;
        int taskTypeClassificationIndex = getPrimaryResourceClassificationType().equals(ResourceClassificationType.ASSET) ? workTypeworkProjectSeriesFactory.getAssetClassificationZeroIndex() : workTypeworkProjectSeriesFactory.getProviderClassificationZeroIndex();
        if (indexExceedsShortRange(taskTypeClassificationIndex))
            throw new IllegalArgumentException("TaskTypeIndex out of range");
        short workTypeIndex = (short) workTypeworkProjectSeriesFactory.getWorkTypeZeroIndex();

        cycleSubSpanGroup.getCycleSubspanIndexIntSetZeroIndexed().forEach(cs -> {
                    short workerIndex = cs.shortValue();
                    if (increment) {
                        liveStateForClassification.incrementAndGet(workerIndex, (short) taskTypeClassificationIndex);
                        liveStateForIndividualWorkTypes.incrementAndGet(workerIndex, workTypeIndex);
                    } else {
                        liveStateForClassification.decrementAndGet(workerIndex, (short) taskTypeClassificationIndex);
                        liveStateForIndividualWorkTypes.decrementAndGet(workerIndex, workTypeIndex);
                    }
                }
        );
    }

    private ResourceClassificationType getPrimaryResourceClassificationType() {
        return scheduleBom.getWorkTypeData().getPrimaryResourceClassificationType();
    }

    private WorkTypeAreaRankDto[] getWorkTypeAreaRankDtos() {
        return scheduleBom.getWorkTypeData().getWorkTypeAreaRankDtos();
    }

    private void initializeLiveState() {
        int workTypeArrayLength = getWorkTypeAreaRankDtos().length;
        int cycleSubspanArrayLength = this.scheduleBom.getCycleData().getCycleSubspanArrayLength();
        if (workTypeArrayLength > 0xFFFFL) throw new IllegalArgumentException("Task type count exceeded permitted amount. Limited to short range (~32k) for performance reasons.");
        if (cycleSubspanArrayLength > 0xFFFFL) throw new IllegalArgumentException("CycleSubspan count exceeded permitted amount. Limited to short range (~32k) for performance reasons.");
        this.liveStateForIndividualWorkTypes = new AuctionHouseStateShort(Integer.valueOf(cycleSubspanArrayLength).shortValue(), Integer.valueOf(workTypeArrayLength).shortValue());
        int arrayLengthForPrimaryResourceClassificationType = scheduleBom.getWorkTypeData().getArrayLengthForPrimaryResourceClassificationType();
        this.liveStateForClassification = (new AuctionHouseStateShort((short) cycleSubspanArrayLength,(short) arrayLengthForPrimaryResourceClassificationType));
        cycleSubspanGroupIndexQueryCache = new ResourceFlowQueryArray[scheduleBom.getCycleData().getCycleSubspanGroupIndexDtos().length];
    }

    public Collection<Long> getWorkTypeIdList() {
        return scheduleBom.getWorkTypeData().getWorkTypeIdCollection();
    }
}
