package com.futuredyme.Scheduling.TaskSources.Comparators;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.Scheduling.Build.TaskBatchQueue.BoxOwnerAwareTaskBatch;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import lombok.Getter;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Function;

public enum BatchComparator {

    TASK_SIZE(
            factory -> {
                Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskSize = Comparator.comparing(TaskBatch::getTaskSize);
                return taskSize.reversed();
            },
            false),
    BATCH_SIZE(
            factory -> {
                Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> size = Comparator.comparing(TaskBatch::getBatchSize);
                return size;
            },
            false),
    TOTAL_BANDWIDTH(
            factory -> {
                Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> totalBandwidth = Comparator.comparing(TaskBatch::getTotalTaskBandwidth);
                return totalBandwidth.reversed();
            },
            false),
    MAX_BANDWIDTH(
            factory -> {
                Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> maxBandwidth = Comparator.comparing(TaskBatch::getMaxTaskBandwidth);
                return maxBandwidth.reversed();
            },
            false),
    ID(
            factory -> {
                Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> id = Comparator.comparing(TaskBatch::getId);
                return id;
            },
            false),

    // TODO IMPLEMENT
    NETWORK_SIZE(
            factory -> {
                Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> networkSize = Comparator.comparing(factory::getNetworkSize);
                return networkSize.reversed();
            },
            false),

    // TODO IMPLEMENT
    BOX_MAX_TASK_SIZE(
            factory -> {
                Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> boxMaxTaskSize = Comparator.comparing(TaskBatch::getId);
                return boxMaxTaskSize.reversed();
            },
            false),

    // TODO IMPLEMENT
    BOX_GENERATION(
            factory -> {
                Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> boxHierarchy = (batch1, batch2) -> {
                    if (batch1 instanceof BoxOwnerAwareTaskBatch boxedBatch1 && batch2 instanceof BoxOwnerAwareTaskBatch boxedBatch2) {
                    OrganizationWorkPlanDto owner1 = boxedBatch1.getOrganizationWorkPlanDto();
                    OrganizationWorkPlanDto owner2 = boxedBatch2.getOrganizationWorkPlanDto();
                    return factory.getRelativeGeneration(owner1, owner2);
                    } else {
                        return 0;
                    }
                };
                return boxHierarchy;
            },
            false),

    // TODO IMPLEMENT
    BOX_DESCENDANTS(
            factory -> {
                Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> descendantsCount = Comparator.comparing(batch -> factory.getNumberOfDescendantsOfOwner(batch));
                return descendantsCount.reversed();
            },
            false
    ),

    // TODO IMPLEMENT
    BOX_TOTAL_TASK_COUNT(
            factory -> Comparator.comparing(factory::getTotalBoxTaskCount),
            false),

    WORK_TASK_TYPE_INDEX(
            factory -> {
                Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> workTaskTypeIndex = (batch1, batch2) -> {
                    List<Integer> integerList1 = new LinkedList<>(factory.getAggregatedIndexList(batch1));
                    List<Integer> integerList2 = new LinkedList<>(factory.getAggregatedIndexList(batch2));
                    int result = 0;
                    while (result == 0 && !integerList1.isEmpty() && !integerList2.isEmpty()) {
                        Integer integer1 = integerList1.remove(0);
                        Integer integer2 = integerList2.remove(0);
                        if (integer1 < integer2) result = -1;
                        if (integer2 < integer1) result = 1;
                    }
                    return result;
                };
                return workTaskTypeIndex;
            },
            false);


    protected final Function<Factory, Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>>> creator;
    @Getter
    private final boolean reversible;

    BatchComparator(Function<Factory, Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>>> creator, boolean reversible) {
        this.creator = creator;
        this.reversible = reversible;
    }


}
