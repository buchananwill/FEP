package com.futuredyme.Entities.Metrics;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Algorithms.QueueTree.BuildMetricExtractor;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Function;

public class BuildMetricExtractorWithScheduleContext implements BuildMetricExtractor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric>, SuccessFailureExtractor {
    private final BuildMetric buildMetric = new BuildMetric();
    private final SchedulingContext schedulingContext;

    private final Map<Integer, Integer> successMap = new HashMap<>();
    private final Map<Integer, Integer> failureMap = new HashMap<>();
    private final Map<Long, TaskSourceToMetricEntityConvertor> organizationIdToConvertorMap = new HashMap<>();
    private final Map<TaskSource<?,?>, TaskSourceEntity> activeTaskSourceToEntityMap = new HashMap<>();
    private Auction.AuctionState taskQueueResult;
    private Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> forwardsQueue;
    private Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> backwardsQueue;
    private List<Integer> queueProgress;


    public BuildMetricExtractorWithScheduleContext(SchedulingContext schedulingContext) {
        this.schedulingContext = schedulingContext;
    }


    @Override
    public int getTotalAllocationLoops() {
        return buildMetric.getTotalAllocationLoops();
    }

    @Override
    public void incrementTotalAllocationLoops() {
        buildMetric.incrementTotalAllocationLoops();
    }



    @Override
    public void cacheTaskQueueResult(Auction.AuctionState taskQueueResult, Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> forwardsQueue, Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> backwardsQueue, List<Integer> queueProgress) {
        this.taskQueueResult = taskQueueResult;
        this.forwardsQueue = forwardsQueue;
        this.backwardsQueue = backwardsQueue;
        this.queueProgress = queueProgress;
    }


    public BuildMetric getBuildMetric(Schedule schedule, IdToEntitiesMapper idToEntitiesMapper) {
        buildMetric.setFinalState(taskQueueResult);
        buildMetric.setSchedule(schedule);
        Integer previousNode = null;
        for (Integer node : queueProgress) {
            if (previousNode != null) {
                if (previousNode < node) {
                    successMap.compute(previousNode, (key, oldValue) -> oldValue == null ? 1 : oldValue + 1);
                } else {
                    failureMap.compute(previousNode, (key, oldValue) -> oldValue == null ? 1 : oldValue + 1);
                }
            }
            previousNode = node;
        }
        if (taskQueueResult.equals(Auction.AuctionState.SUCCESS)) {
            successMap.put(previousNode, 1);
        }

        logFinalQueueMetrics(idToEntitiesMapper);
        return buildMetric;
    }

    /***/
    private void logFinalQueueMetrics(IdToEntitiesMapper idToEntitiesMapper) {
        createTaskSourceMap(idToEntitiesMapper);

        Iterator<TaskBatch<WorkProjectSeriesFactory,CycleWorkerGrouping>> taskBatchIterator;
        if (!forwardsQueue.isEmpty() && !backwardsQueue.isEmpty()) {
            throw new IllegalStateException("Partially completed builds not yet supported");
        }
        if (forwardsQueue.isEmpty()) {
            taskBatchIterator = backwardsQueue.descendingIterator();
        } else {
            taskBatchIterator = forwardsQueue.iterator();
        }
        int nodeCount = 0;
        while (taskBatchIterator.hasNext()) {
            TaskBatch<WorkProjectSeriesFactory,CycleWorkerGrouping> next = taskBatchIterator.next();
            QueueTreeNode queueTreeNode = buildMetric.addNode(nodeCount, this);

            for (TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> task : next.getTasks()) {
                TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> taskSource = task.getTaskSource();
                TaskSourceEntity entityTaskSourceEntity = activeTaskSourceToEntityMap.get(taskSource);
                QueueTreeNodeTask queueTreeNodeTask = queueTreeNode.addTask(entityTaskSourceEntity);
                CycleSubspanGroup cycleSubspanGroup = getCycleSubspanGroup(idToEntitiesMapper::getCycleSubspanGroup, task);
                queueTreeNodeTask.setOutcome(cycleSubspanGroup);
            }

            nodeCount++;

            extractInfinityCounts(next);
        }

    }

    // TODO: check over this method in depth.
    private void extractInfinityCounts(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> next) {
        next.getTasks().stream()
                .map(TaskRequest::getTaskSource)
                .map(TaskSource::getNodeLinks)
                .flatMap(List::stream)
                .distinct()
                .forEach(cycleFactory -> cycleFactory.linkWorkProjectSeriesMetrics(buildMetric));
    }

    private static @Nullable CycleSubspanGroup getCycleSubspanGroup(Function<Long, CycleSubspanGroup> idToCycleSubspanGroupFunction, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> task) {
        Optional<CycleWorkerGrouping> outcome = Optional.ofNullable(task.getOutcome());
        return outcome.map(CycleWorkerGrouping::getCycleSubspanGroupIndexDto)
                .map(CycleSubspanGroupIndexDto::cycleSubspanGroupId)
                .map(idToCycleSubspanGroupFunction)
                .orElse(null);
    }

    private void createTaskSourceMap(IdToEntitiesMapper idToEntitiesMapper) {
        List<OrganizationWorkPlanDto> unwrappedNodeList = schedulingContext.getScheduleBom().getWorkPlanData().getOrganizationDtoGraphDto().getUnwrappedNodeList();
        TaskSourceBoxCache taskSourceBoxCache = schedulingContext.getTaskSourceBoxCache();
        PartyBoxCache partyBoxCache = schedulingContext.getPartyBoxCache();
        for (OrganizationWorkPlanDto organizationWorkPlanDto : unwrappedNodeList) {
            Organization organization = idToEntitiesMapper.getOrganization(organizationWorkPlanDto.id());
            NoOverlapDomainBox box = partyBoxCache.getBox(organizationWorkPlanDto);
            List<WorkSchemaNodeTaskSource> taskSourceList = taskSourceBoxCache.getTaskSourceList(box);
            TaskSourceToMetricEntityConvertor taskSourceToMetricEntityConvertor = new TaskSourceToMetricEntityConvertor(organization, idToEntitiesMapper::getWorkSchemaNode, buildMetric.getSchedule(), this::cacheSourceAndEntity);
            taskSourceList.forEach(workSchemaNodeTaskSource -> workSchemaNodeTaskSource.accept(taskSourceToMetricEntityConvertor));
            cacheOrganizationAndConvertor(organization, taskSourceToMetricEntityConvertor);
        }
    }

    private void cacheOrganizationAndConvertor(Organization organization, TaskSourceToMetricEntityConvertor taskSourceToMetricEntityConvertor) {
        organizationIdToConvertorMap.put(organization.getId(), taskSourceToMetricEntityConvertor);
    }

    private void cacheSourceAndEntity(WorkSchemaNodeTaskSource taskSource, TaskSourceEntity entityTaskSourceEntity) {
        activeTaskSourceToEntityMap.putIfAbsent(taskSource, entityTaskSourceEntity);
    }

    @Override
    public int getSuccessCount(int nodeNumber) {
        return successMap.getOrDefault(nodeNumber, 0);
    }

    @Override
    public int getFailureCount(int nodeNumber) {
        return failureMap.getOrDefault(nodeNumber, 0);
    }
}
