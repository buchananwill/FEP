package com.futuredyme.Scheduling.TaskSources.CostFunctions;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkTaskTypeConcurrencySnapshot;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PartyCycleSubspanConcurrencyFunction extends CycleSubspanSpecificConcurrencyCostFunction<Party> {

    public PartyCycleSubspanConcurrencyFunction(WorkTaskTypeConcurrencySnapshot<Party> snapshot, WorkTaskType workTaskTypeThisRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap) {
        super(snapshot, workTaskTypeThisRequest, workTaskTypeBandwidthMap);
    }

    public static class Creator implements CostFunctionCreator{
        private final Function<AllocationContext, WorkTaskTypeConcurrencySnapshot<Party>> snapshotFunction;

        public Creator(Function<AllocationContext, WorkTaskTypeConcurrencySnapshot<Party>> snapshotFunction) {
            this.snapshotFunction = snapshotFunction;
        }

        @Override
        public CycleSubspanGroupCostFunction createWith(AllocationContext allocationContext, WorkProjectSeriesFactory workProjectSeriesFactory, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
            return new PartyCycleSubspanConcurrencyFunction(snapshotFunction.apply(allocationContext), workProjectSeriesFactory.getWorkTaskType(taskRequest), workProjectSeriesFactory.getTaskRequestToWorkTaskTypeBandwidthMap(taskRequest));
        }
    }

    @Override
    protected BiPredicate<Set<WorkTaskType>, Set<Party>> getInspectionPredicate(CycleSubspanGroup cycleSubspanGroup) {
        return (setWorkTaskTypes, setOfParties) -> {
            Set<CycleSubspan> cycleSubSpans = cycleSubspanGroup.getCycleSubSpans();
            Map<WorkTaskType, Map<ProviderRoleType, Long>> expandedMapOfProviderCountsNeeded = getWorkTaskTypeBandwidthMap().entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            workTaskTypeIntegerEntry -> {
                                Map<ProviderRoleType, Long> roleToCountMap = workTaskTypeIntegerEntry.getKey().getProviderRoleTypeCountMap();
                                return MappingFunctions.replaceValuesKeepKeys(roleToCountMap, count -> count * workTaskTypeIntegerEntry.getValue());
                            }
                    ));
            WorkTaskTypeConcurrencySnapshot<Party> snapshot = getSnapshot();
            Map<CycleSubspan, Set<WorkProjectSeries>> allocationsAcross = snapshot.getAllocationsAcross(cycleSubspanGroup, setWorkTaskTypes);
            Set<Party> partiesAvailableThisCsg = setOfParties.stream()
                    .filter(party -> party.isAvailable(cycleSubSpans))
                    .collect(Collectors.toSet());
            return allocationsAcross.entrySet().stream().allMatch((entry) -> {
                Set<WorkProjectSeries> workProjectSeriesSet = entry.getValue();
                Map<WorkProjectSeries, Map<ProviderRoleType, Long>> collect = workProjectSeriesSet.stream().collect(Collectors.toMap(
                        Function.identity(),
                        WorkProjectSeries::getProviderRoleTypeCountMap
                ));
                Map<WorkTaskType, List<WorkProjectSeries>> workTaskTypeListMap = workProjectSeriesSet.stream().collect(Collectors.groupingBy(WorkProjectSeries::getWorkTaskType));

                // TODO Replace this numerical check with a detailed look at whether we have enough of each specific WorkTaskType-ProviderType pairing.
                return expandedMapOfProviderCountsNeeded.entrySet().stream().map(outerMapEntry -> {
                    Long sumOfDelta = getSumOfMap(outerMapEntry.getValue());
                    Long sumOfExisting = Optional.ofNullable(workTaskTypeListMap.get(outerMapEntry.getKey())).map(list -> list.stream().map(collect::get).map(PartyCycleSubspanConcurrencyFunction::getSumOfMap).reduce(Long::sum).orElse(0L)).orElse(0L);
                    return sumOfDelta + sumOfExisting;
                }).allMatch(sum -> sum <= partiesAvailableThisCsg.size());
            });

        };
    }

    private static @NotNull Long getSumOfMap(Map<ProviderRoleType, Long> providerRoleTypeLongMap) {
        return providerRoleTypeLongMap.values().stream().reduce(Long::sum).orElse(0L);
    }
}
