package com.futuredyme.Scheduling.TaskSources.Factories.Carousel;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Artifacts.FlexibleEntryToken;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class CarouselFactoryFeeManager {

    private final CarouselSchemaNodeFactory carouselSchemaNodeFactory;
    // TODO make this final and constructor injection.
    private final Supplier<AllocationContext> allocationContextSupplier;

    public CarouselFactoryFeeManager(CarouselSchemaNodeFactory carouselSchemaNodeFactory, Supplier<AllocationContext> allocationContextSupplier) {
        this.carouselSchemaNodeFactory = carouselSchemaNodeFactory;
        this.allocationContextSupplier = allocationContextSupplier;
    }

    public double offerFee(CycleWorkerGrouping cycleWorkerGrouping, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        boolean isDomainFeasible = carouselSchemaNodeFactory.getWorkerDomainManager().workerGroupingIsDomainFeasible(cycleWorkerGrouping);
        if (!isDomainFeasible) return Double.POSITIVE_INFINITY;

        CycleSubspanGroupIndexDto cycleSubSpanGroup = cycleWorkerGrouping.getCycleSubspanGroup();
        EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> entryTokenManager = carouselSchemaNodeFactory.getEntryTokenManager();

        List<Double> list = new ArrayList<>();


        int entryTokenSize = Math.toIntExact(cycleSubSpanGroup.size());

        // Entry token is set to live when in use by an auction.
        EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryEntryToken = entryTokenManager.findLiveEntryToken();

        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequestFromToken = entryTokenManager.getTaskRequestFromToken(cycleFactoryEntryToken);

        if (entryTokenSize!=cycleFactoryEntryToken.size()) throw new IllegalArgumentException("Wrong entry token retrieved");

        Map<WorkSchemaNodeTaskSource, FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> cycleFactoryFlexibleEntryTokenMap = carouselSchemaNodeFactory.getFlexibleTaskRequestMap().get(taskRequestFromToken);

        boolean checkForFlexi = cycleFactoryFlexibleEntryTokenMap !=null && !cycleFactoryFlexibleEntryTokenMap.isEmpty();

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> cycleFactoryEntryTokenMap = carouselSchemaNodeFactory.getOuterTaskToMiddleWareTaskMap().get(taskRequestFromToken);

        Set<WorkSchemaNodeTaskSource> cycleFactories = cycleFactoryEntryTokenMap.keySet();

        Map<Integer, List<CycleSubspanGroupIndexDto>> cacheOfSmallerCycleSubspanGroups = allocationContextSupplier.get().getCacheOfSmallerCycleSubspanGroups(cycleSubSpanGroup.cycleSubspanGroupIndex());

        for (WorkSchemaNodeTaskSource taskSource : cycleFactories) {
            Optional<FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> flexibleEntryTokenOptional = Optional.empty();
            if (checkForFlexi) {
                flexibleEntryTokenOptional =  Optional.ofNullable(cycleFactoryFlexibleEntryTokenMap.get(taskSource));
            }
            if (flexibleEntryTokenOptional.isPresent()){
                FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryFlexibleEntryToken = flexibleEntryTokenOptional.get();

                Integer size = cycleFactoryFlexibleEntryToken.getEntryToken().size();

                // Todo:  Use the smaller groups to find a cheapest cost and enter that.
                List<CycleSubspanGroupIndexDto> cycleSubspanGroups = cacheOfSmallerCycleSubspanGroups.get(size);
                double bestFee = Double.POSITIVE_INFINITY;
                CycleSubspanGroupIndexDto optimalGroup = null;
                for (CycleSubspanGroupIndexDto cycleSubspanGroup : cycleSubspanGroups) {
                    double offeredFee = taskSource.offerFee(cycleWorkerGrouping, cycleFactoryFlexibleEntryToken.getTaskRequest());
                    if (offeredFee <= bestFee) {
                        bestFee = offeredFee;
                        optimalGroup = cycleSubspanGroup;
                    }
                }
                cycleFactoryFlexibleEntryToken.addOptimalMapping(cycleSubSpanGroup, optimalGroup);
                list.add(bestFee);
            } else {
                TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> request = cycleFactoryEntryTokenMap.get(taskSource);
                Double offerFee = taskSource.offerFee(cycleWorkerGrouping, request);
                list.add(offerFee);
            }
        }
        if (list.stream().anyMatch(aDouble -> aDouble.isInfinite())) {
            return Double.POSITIVE_INFINITY;
        }
        return list.stream().reduce(Double::sum).map(aDouble -> aDouble / list.size()).orElse(0D);
    }
}
