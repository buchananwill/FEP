package com.futuredyme.Scheduling.TaskSources.Factories.Carousel;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Artifacts.FlexibleEntryToken;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class CarouselFactoryFeeManager {

    private final CarouselSchemaNodeFactory carouselSchemaNodeFactory;

    public CarouselFactoryFeeManager(CarouselSchemaNodeFactory carouselSchemaNodeFactory) {
        this.carouselSchemaNodeFactory = carouselSchemaNodeFactory;
    }

    public int offerFee(CycleWorkerGrouping cycleWorkerGrouping, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        boolean isDomainFeasible = carouselSchemaNodeFactory.getWorkerDomainManager().workerGroupingIsDomainFeasible(cycleWorkerGrouping);
        if (!isDomainFeasible) return Integer.MAX_VALUE;

        CycleSubspanGroup cycleSubSpanGroup = cycleWorkerGrouping.getCycleSubspanGroup();
        EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> entryTokenManager = carouselSchemaNodeFactory.getEntryTokenManager();

        if (carouselSchemaNodeFactory.getTaskBatchForwardsQueue()==null) carouselSchemaNodeFactory.initTaskBatchForwardsQueue();
        List<Integer> list = new ArrayList<>();


        int entryTokenSize = cycleSubSpanGroup.getSize();

        // Entry token is set to live when in use by an auction.
        EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryEntryToken = entryTokenManager.findLiveEntryToken();

        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequestFromToken = entryTokenManager.getTaskRequestFromToken(cycleFactoryEntryToken);

        if (entryTokenSize!=cycleFactoryEntryToken.size()) throw new IllegalArgumentException("Wrong entry token retrieved");

        Map<WorkSchemaNodeTaskSource, FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> cycleFactoryFlexibleEntryTokenMap = carouselSchemaNodeFactory.getFlexibleTaskRequestMap().get(taskRequestFromToken);

        boolean checkForFlexi = cycleFactoryFlexibleEntryTokenMap !=null && !cycleFactoryFlexibleEntryTokenMap.isEmpty();

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> cycleFactoryEntryTokenMap = carouselSchemaNodeFactory.getOuterTaskToMiddleWareTaskMap().get(taskRequestFromToken);

        Set<WorkSchemaNodeTaskSource> cycleFactories = cycleFactoryEntryTokenMap.keySet();

        Map<Integer, Set<CycleSubspanGroup>> cacheOfSmallerCycleSubspanGroups = new HashMap<>();

        for (WorkSchemaNodeTaskSource taskSource : cycleFactories) {
            Optional<FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> flexibleEntryTokenOptional = Optional.empty();
            if (checkForFlexi) {
                flexibleEntryTokenOptional =  Optional.ofNullable(cycleFactoryFlexibleEntryTokenMap.get(taskSource));
            }
            if (flexibleEntryTokenOptional.isPresent()){
                FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryFlexibleEntryToken = flexibleEntryTokenOptional.get();
                Set<CycleSubspan> cycleSubSpans = cycleSubSpanGroup.getCycleSubSpans();
                Integer size = cycleFactoryFlexibleEntryToken.getEntryToken().size();
                if (!cacheOfSmallerCycleSubspanGroups.containsKey(size)) {
                    Set<CycleSubspanGroup> smallerGroups = cycleSubSpans.stream()
                            .map(CycleSubspan::getCycleSubspanJoins)
                            .flatMap(Collection::stream)
                            .map(CycleSubspanJoin::getCycleSubspanGroup)
                            .filter(cycleSubspanGroupInStream -> cycleSubspanGroupInStream.getSize().equals(size))
                            .filter(cycleSubspanGroupInStream -> cycleSubSpans.containsAll(cycleSubspanGroupInStream.getCycleSubSpans()))
                            .collect(Collectors.toSet());

                    int cycleDay = cycleSubSpanGroup.getCycleDay();
                    Set<LocalTime> startTimes = cycleSubSpanGroup.getCycleSubSpans().stream().map(CycleSubspan::getStartTime).collect(Collectors.toSet());
                    for (CycleSubspanGroup smallerGroup : smallerGroups) {
                        if (!startTimes.contains(smallerGroup.getStartTime()) || smallerGroup.getCycleDay() != cycleDay)
                            System.out.println("What the numpty?");
                    }

                    cacheOfSmallerCycleSubspanGroups.put(size, smallerGroups);
                }
                // Todo:  Use the smaller groups to find a cheapest cost and enter that.
                Set<CycleSubspanGroup> cycleSubspanGroups = cacheOfSmallerCycleSubspanGroups.get(size);
                int bestFee = Integer.MAX_VALUE;
                CycleSubspanGroup optimalGroup = null;
                for (CycleSubspanGroup cycleSubspanGroup : cycleSubspanGroups) {
                    int offeredFee = taskSource.offerFee(cycleWorkerGrouping, cycleFactoryFlexibleEntryToken.getTaskRequest());
                    if (offeredFee <= bestFee) {
                        bestFee = offeredFee;
                        optimalGroup = cycleSubspanGroup;
                    }
                }
                cycleFactoryFlexibleEntryToken.addOptimalMapping(cycleSubSpanGroup, optimalGroup);
                list.add(bestFee);
            } else {
                TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> request = cycleFactoryEntryTokenMap.get(taskSource);
                int offerFee = taskSource.offerFee(cycleWorkerGrouping, request);
                list.add(offerFee);
            }
        }
        if (list.stream().anyMatch(anInteger -> anInteger.equals(Integer.MAX_VALUE))) {
            return Integer.MAX_VALUE;
        }
        return list.stream().mapToInt(Integer::intValue).reduce(TaskCost::cappedSum).orElse(0); // Has risk of several large carousel costs hitting the cap.
    }
}
