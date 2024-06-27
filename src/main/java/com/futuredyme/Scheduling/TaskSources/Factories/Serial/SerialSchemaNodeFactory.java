package com.futuredyme.Scheduling.TaskSources.Factories.Serial;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchemaList;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchemaListItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.AbstractSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.AggregatingEntryTokenManager;
import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Managers.AggregateCycleTessellatable;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Where the {@link CarouselSchemaNodeFactory} allocates all its source in a parallel stack,
 * the SerialSchemaNodeFactory allocates all its sources in a linear manner. <br>
 * <ul>
 *     <li>{@link WorkSchemaList} allows the items to be given arbitrary priority for order and ratio of allocation.</li>
 *     <li><{@link CarouselGroup} uses the Carousel Ordinal for priority, and equal allocation ratio./li>
 * </ul>
 */
public class SerialSchemaNodeFactory extends AbstractSchemaNodeFactory {

    private final Map<WorkSchemaNodeTaskSource, WorkSchemaListItem> listItemTaskSources;
    private final AggregateCycleTessellatable aggregateCycleTessellatable = new AggregateCycleTessellatable(this::getEntryTokenManager);
    private final Map<WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>, Deque<WorkSchemaNodeTaskSource>> workerGroupingToTaskSourceMap = new HashMap<>();
    private final Deque<WorkSchemaNodeTaskSource> taskSourceDeque = new ArrayDeque<>();
    private final CarouselGroup carouselGroup;
    private final WorkSchemaList workSchemaList;
    private final Map<WorkSchemaNodeTaskSource, Carousel> sourceToCarouselMap;
    private final Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkSchemaNodeTaskSource> taskRequestToSourceMap = new HashMap<>();
    private final Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>,TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskRequestToInnerRequestMap = new HashMap<>();
    private final SerialDomainManager serialDomainManager = new SerialDomainManager(this);
    private final EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> entryTokenManager;
    private final TreeSet<WorkSchemaNodeTaskSource> taskSourceTreeSet = new TreeSet<>(getTaskSourceComparator());

    public SerialSchemaNodeFactory(Map<WorkSchemaNodeTaskSource, WorkSchemaListItem> sourceToListItemMap, WorkSchemaList workSchemaList) {
        this.listItemTaskSources = sourceToListItemMap;
        this.workSchemaList = workSchemaList;
        this.carouselGroup = null;
        this.sourceToCarouselMap = null;
        entryTokenManager = new AggregatingEntryTokenManager(this, sourceToListItemMap.keySet());
        taskSourceTreeSet.addAll(sourceToListItemMap.keySet());
    }

    public SerialSchemaNodeFactory(Map<WorkSchemaNodeTaskSource, Carousel> sourceToCarouselMap, CarouselGroup carouselGroup) {
        this.sourceToCarouselMap = sourceToCarouselMap;
        this.listItemTaskSources = null;
        this.workSchemaList = null;
        this.carouselGroup = carouselGroup;
        entryTokenManager = new AggregatingEntryTokenManager(this, sourceToCarouselMap.keySet());
        taskSourceTreeSet.addAll(sourceToCarouselMap.keySet());
    }

    private Comparator<WorkSchemaNodeTaskSource> getTaskSourceComparator() {
        return (source1, source2) -> {
            if (source1.equals(source2)) return 0;
            int maxUnallocatedTokenSize1 = source1.getMaxUnallocatedTokenSize();
            int maxUnallocatedTokenSize2 = source2.getMaxUnallocatedTokenSize();
            if (maxUnallocatedTokenSize1 != maxUnallocatedTokenSize2)
                return maxUnallocatedTokenSize2 - maxUnallocatedTokenSize1;

            int releasedTaskVolume1 = getReleasedTaskTokenVolume(source1);
            int releasedTaskVolume2 = getReleasedTaskTokenVolume(source2);

            if (listItemTaskSources != null) {
                WorkSchemaListItem workSchemaListItem1 = listItemTaskSources.get(source1);
                WorkSchemaListItem workSchemaListItem2 = listItemTaskSources.get(source2);

                Float priority1 = workSchemaListItem1.getPriority();
                Float priority2 = workSchemaListItem2.getPriority();
                int priorityComparison = priority1.compareTo(priority2) * -1;

                float dominanceTaskVolume1 = releasedTaskVolume1 / workSchemaListItem1.getDominanceFactor();
                float dominanceTaskVolume2 = releasedTaskVolume2 / workSchemaListItem2.getDominanceFactor();

                int dominanceComparison = Float.compare(dominanceTaskVolume1, dominanceTaskVolume2);

                if (priorityComparison == 0) return dominanceComparison;
                if (priorityComparison < 0) return dominanceComparison;
                else return dominanceComparison * -1;
            } else if (sourceToCarouselMap != null) {
                Carousel carousel1 = sourceToCarouselMap.get(source1);
                Carousel carousel2 = sourceToCarouselMap.get(source2);
                int ordinalComparison = carousel1.getCarouselOrdinal().compareTo(carousel2.getCarouselOrdinal());
                int taskVolumeComparison = Integer.compare(releasedTaskVolume1, releasedTaskVolume2);
                if (taskVolumeComparison == 0) return ordinalComparison;
                else return taskVolumeComparison;
            } else throw new IllegalStateException("Cannot perform comparison without either SchemaListItem or Carousel reference map");
        };
    }

    private int getReleasedTaskTokenVolume(WorkSchemaNodeTaskSource workSchemaNodeTaskSource) {
        return 1; // todo implement!
    }

    @Override
    public List<WorkTaskType> getWorkTaskTypesForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return getTaskSource(taskRequest).getWorkTaskTypesForRequest(taskRequest);
    }

    private WorkSchemaNodeTaskSource getTaskSource(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return taskRequestToSourceMap.get(taskRequest);
    }

    @Override
    public double offerFee(CycleWorkerGrouping workerGrouping, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        if (workerGroupingToTaskSourceMap.containsKey(workerGrouping)) return Double.POSITIVE_INFINITY;

        return getTaskSource(taskRequest).offerFee(workerGrouping, taskRequest);
    }

    @Override
    public SerialSchemaNodeFactory unboxSource() {
        return this;
    }

    @Override
    public int getTotalTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return getTaskSource(taskRequest).getTotalTaskBandwidth(taskRequest);
    }

    @Override
    public int getMaxTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return getTaskSource(taskRequest).getMaxTaskBandwidth(taskRequest);
    }

    @Override
    public List<WorkProjectSeriesFactory> getNodeLinks() {
        Set<WorkSchemaNodeTaskSource> sourceSet = getWorkSchemaNodeTaskSources();
        return coalesceSourceStream(sourceSet, WorkSchemaNodeTaskSource::getNodeLinks)
                .toList();
    }

    protected @NotNull Set<WorkSchemaNodeTaskSource> getWorkSchemaNodeTaskSources() {
        return listItemTaskSources != null ? listItemTaskSources.keySet()
                : sourceToCarouselMap != null ? sourceToCarouselMap.keySet()
                : new HashSet<>();
    }

    protected static <T> Stream<T> coalesceSourceStream(Set<WorkSchemaNodeTaskSource> sourceSet, Function<WorkSchemaNodeTaskSource, Collection<T>> tPath) {
        return sourceSet.stream()
                .map(tPath)
                .flatMap(Collection::stream);
    }

    @Override
    public List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedTokenList() {
        return coalesceSourceStream(getWorkSchemaNodeTaskSources(), WorkSchemaNodeTaskSource::getUnusedTokenList).toList();
    }

    @Override
    public List<WorkProjectSeries> build() {
        return coalesceSourceStream(getWorkSchemaNodeTaskSources(), (source) -> {
            if (source instanceof AbstractSchemaNodeFactory concreteChild) return concreteChild.build();
            else return new ArrayList<>();
        }).toList();
    }

    @Override
    public void setAllocationCostFunctionGenerator(AllocationCostFunctionGenerator allocationCostFunctionGenerator) {
        getWorkSchemaNodeTaskSources().forEach(source -> {
            if (source instanceof AbstractSchemaNodeFactory concreteChild) concreteChild.setAllocationCostFunctionGenerator(allocationCostFunctionGenerator);
        });
    }

    @Override
    public Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        return coalesceSourceStream(getWorkSchemaNodeTaskSources(), source -> {
            if (source instanceof AbstractSchemaNodeFactory concreteChild) return concreteChild.establishQueueTreeNodeLink(cycleSubspanGroup, queueTreeNode);
            else return new HashSet<>();
        }).collect(Collectors.toSet());
    }

    @Override
    protected WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerDomainManager() {
        return serialDomainManager;
    }

    @Override
    protected EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getEntryTokenManager() {
        return this.entryTokenManager;
    }

    @Override
    public void setWorkTaskTypeBandwidthsForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap) {
        taskRequestToSourceMap.get(taskRequest).setWorkTaskTypeBandwidthsForRequest(taskRequest, workTaskTypeBandwidthMap);
    }

    @Override
    protected TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> processTaskRequestQuery(@Nullable Integer size) {
        if (taskSourceTreeSet.isEmpty()) throw new IllegalStateException("Cannot process task queries with an empty tree set");
        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> nextRequest = size == null ? entryTokenManager.getNextUnallocatedTask() : entryTokenManager.getTaskOfSize(size);
        WorkSchemaNodeTaskSource nextChildSource = null;
        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> nextChildRequest = null;
        if (size == null) {
            nextChildSource = Optional.ofNullable(taskSourceTreeSet.first()).orElseThrow();
        } else {
            nextChildSource = taskSourceTreeSet.stream().filter(workSchemaNodeTaskSource -> workSchemaNodeTaskSource.hasTokensOfSize(size)).findFirst().orElseThrow();
        }
        taskSourceTreeSet.remove(nextChildSource);
        nextChildRequest = size == null ? nextChildSource.getTaskRequest() : nextChildSource.getTaskRequest(size);
        taskRequestToInnerRequestMap.put(nextRequest, nextChildRequest);
        taskRequestToSourceMap.put(nextChildRequest, nextChildSource);
        taskSourceTreeSet.add(nextChildSource);
        return nextRequest;
    }

    @Override
    protected CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> getCanTessellate() {
        return aggregateCycleTessellatable;
    }

    protected Map<WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>, Deque<WorkSchemaNodeTaskSource>> getWorkerGroupingToTaskSourceMap() {
        return workerGroupingToTaskSourceMap;
    }

    protected Deque<WorkSchemaNodeTaskSource> getTaskSourceDeque() {
        return taskSourceDeque;
    }
}
