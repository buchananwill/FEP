package com.futuredyme.Scheduling.TaskSources.Factories.Serial;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.QueueTree.QueueProcessInterceptor;
import com.futuredyme.Algorithms.QueueTree.QueueProcessObserver;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.QueueTreeNodeTask;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.AbstractSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.AggregatingEntryTokenManager;
import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Managers.AggregateCycleTessellatable;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.TaskSources.Interfaces.TaskSourceVisitor;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Where the {@link CarouselSchemaNodeFactory} allocates all its source in a parallel stack,
 * the SerialSchemaNodeFactory allocates all its sources in a linear manner. <br>
 * <ul>
 *     <li><{@link CarouselGroup} uses the Carousel Ordinal for priority, and equal allocation ratio.</li>
 *     <li>The priority and dominance ratio can be set arbitrarily on each {@link WorkSchemaNode}</li>
 * </ul>
 */
public class SerialSchemaNodeFactory extends AbstractSchemaNodeFactory {

    private final Deque<WorkSchemaNodeTaskSource> taskSourceDeque = new ArrayDeque<>(); // TODO For this to work, the ordered of tasks released by this class must be preserved in the outside queue. IS IT?
    private final Set<WorkSchemaNodeTaskSource> taskSourceSet;
    private final Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkSchemaNodeTaskSource> innerRequestToSourceMap = new HashMap<>();
    private final Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskRequestToInnerRequestMap = new HashMap<>();
    private final SerialDomainManager serialDomainManager = new SerialDomainManager(this);
    private final EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> entryTokenManager;
    private final AggregateCycleTessellatable aggregateCycleTessellatable = new AggregateCycleTessellatable();
    private final TreeSet<WorkSchemaNodeTaskSource> taskSourceTreeSet = new TreeSet<>(getTaskSourceComparator());

    public SerialSchemaNodeFactory(List<WorkSchemaNodeTaskSource> workSchemaNodeTaskSources, WorkSchemaNodeDto workSchemaNode, SchedulingContext schedulingContext) {
        super(workSchemaNode, schedulingContext);
        this.taskSourceSet = new HashSet<>(workSchemaNodeTaskSources);

        entryTokenManager = new AggregatingEntryTokenManager(this, taskSourceSet);
        taskSourceTreeSet.addAll(taskSourceSet);
        shareWorkTypeMapWithDescendants(taskSourceSet, getWorkTypeIndexBandwidthMapForTaskRequest());
    }

    @Override
    public void setWorkTypeBandwidthMap(Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<Integer, Integer>> workTypeIndexToBandwidthMap) {
        super.setWorkTypeBandwidthMap(workTypeIndexToBandwidthMap);
        shareWorkTypeMapWithDescendants(taskSourceSet, workTypeIndexToBandwidthMap);
    }

    private void shareWorkTypeMapWithDescendants(Set<WorkSchemaNodeTaskSource> taskSources, Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<Integer, Integer>> workTypeBandwidthMap) {
        for (WorkSchemaNodeTaskSource taskSource : taskSources) {
            taskSource.setWorkTypeBandwidthMap(workTypeBandwidthMap);
        }
    }

    @Override
    public int getTotalExpectedAllocationVolume() {
        return taskSourceSet.stream()
                .map(WorkSchemaNodeTaskSource::getTotalExpectedAllocationVolume)
                .reduce(Integer::sum)
                .orElse(0);
    }

    @Override
    public List<WorkProjectSeriesAssignment> mapToAssignment(BiFunction<WorkProjectSeriesFactory, WorkSchemaNodeDto, WorkProjectSeriesAssignment> assignmentMapper) {
        return taskSourceSet.stream().map(source -> source.mapToAssignment(assignmentMapper)).flatMap(List::stream).toList();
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
            WorkSchemaNodeDto workSchemaNode1 = source1.getWorkSchemaNode();
            WorkSchemaNodeDto workSchemaNode2 = source2.getWorkSchemaNode();

            Float priority1 = workSchemaNode1.getPriority();
            Float priority2 = workSchemaNode2.getPriority();
            int priorityComparison = priority1.compareTo(priority2) * -1;

            float dominanceTaskVolume1 = releasedTaskVolume1 / workSchemaNode1.getDominanceFactor();
            float dominanceTaskVolume2 = releasedTaskVolume2 / workSchemaNode2.getDominanceFactor();

            int dominanceComparison = Float.compare(dominanceTaskVolume1, dominanceTaskVolume2);

            if (dominanceComparison == 0 && priorityComparison == 0) {
                return  source1.hashCode() - source2.hashCode();
            }

            if (priorityComparison == 0) return dominanceComparison;
            if (priorityComparison < 0) return dominanceComparison;
            else return dominanceComparison * -1;

        };
    }

    private int getReleasedTaskTokenVolume(WorkSchemaNodeTaskSource workSchemaNodeTaskSource) {
        return taskRequestToInnerRequestMap.values()
                .stream().filter(request -> request.getTaskSource().equals(workSchemaNodeTaskSource))
                .map(TaskRequest::getEntryTokenSize)
                .reduce(Integer::sum)
                .orElse(0);
    }

    @Override
    public List<Integer> getWorkTypeZeroIndicesForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return new DelegateFunction<>(WorkSchemaNodeTaskSource::getWorkTypeZeroIndicesForRequest).delegateRequestToInnerSource(taskRequest);
    }

    private TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> getInnerRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return taskRequestToInnerRequestMap.get(taskRequest);
    }

    private WorkSchemaNodeTaskSource getWorkSchemaNodeTaskSource(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> innerRequest) {
        return innerRequestToSourceMap.get(innerRequest);
    }

    @Override
    public double offerFee(CycleWorkerGrouping workerGrouping, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        if (aggregateCycleTessellatable.getAssignedWorkers().stream().anyMatch(worker -> workerGrouping.getWorkers().contains(worker))) return Double.POSITIVE_INFINITY;
        return new DelegateFunction<>((source, request) -> source.offerFee(workerGrouping, request)).delegateRequestToInnerSource(taskRequest);
    }

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        new DelegateFunction<>((source, request) -> {
            source.receiveWorkerGrouping(workerGrouping, request);
            return true;
        }).delegateRequestToInnerSource(taskRequest);
        aggregateCycleTessellatable.getAssignedWorkers().addAll(workerGrouping.getWorkers());
        taskSourceDeque.addLast(taskSourceDeque.pollFirst());
        super.receiveWorkerGrouping(workerGrouping, taskRequest);
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        new DelegateFunction<>((source, request) -> {
            source.recallWorkerGrouping(workerGrouping, request);
            return true;
        });
        aggregateCycleTessellatable.getAssignedWorkers().removeAll(workerGrouping.getWorkers());
        taskSourceDeque.addFirst(taskSourceDeque.pollLast());
        super.recallWorkerGrouping(workerGrouping, taskRequest);
    }

    @Override
    public SerialSchemaNodeFactory unboxSource() {
        return this;
    }

    @Override
    public void setBoxToConstrainCycle(NoOverlapDomainBox boxToConstrainCycle) {
        taskSourceTreeSet.forEach(source -> source.setBoxToConstrainCycle(boxToConstrainCycle));
        super.setBoxToConstrainCycle(boxToConstrainCycle);
    }

    @Override
    public int getTotalTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return new DelegateFunction<>(TaskSource::getTotalTaskBandwidth).delegateRequestToInnerSource(taskRequest);
    }

    @Override
    public int getMaxTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return new DelegateFunction<>(TaskSource::getMaxTaskBandwidth).delegateRequestToInnerSource(taskRequest);
    }

    @Override
    public List<WorkProjectSeriesFactory> getNodeLinks() {
        Set<WorkSchemaNodeTaskSource> sourceSet = getWorkSchemaNodeTaskSources();
        return coalesceSourceStream(sourceSet, WorkSchemaNodeTaskSource::getNodeLinks)
                .toList();
    }

    protected @NotNull Set<WorkSchemaNodeTaskSource> getWorkSchemaNodeTaskSources() {
        return taskSourceSet;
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
    public void setAllocationCostFunctionGenerator(AllocationCostFunctionGenerator allocationCostFunctionGenerator) {
        getWorkSchemaNodeTaskSources().forEach(source -> {
            if (source instanceof AbstractSchemaNodeFactory concreteChild)
                concreteChild.setAllocationCostFunctionGenerator(allocationCostFunctionGenerator);
        });
    }

    @Override
    public Set<QueueTreeNodeTask> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        return coalesceSourceStream(getWorkSchemaNodeTaskSources(), source -> {
            if (source instanceof AbstractSchemaNodeFactory concreteChild)
                return concreteChild.establishQueueTreeNodeLink(cycleSubspanGroup, queueTreeNode);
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
    public void setWorkTypeBandwidthsForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest, Map<Integer, Integer> workTypeIndexToBandwidthMap) {
        new DelegateFunction<>((source, request) -> {
            source.setWorkTypeBandwidthsForRequest(request, workTypeIndexToBandwidthMap);
            return true;
        }).delegateRequestToInnerSource(taskRequest);
    }

    @Override
    protected Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getCanTessellate() {
        return aggregateCycleTessellatable.getShape();
    }

    @Override
    protected TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> processTaskRequestQuery(@Nullable Integer size) {
        if (taskSourceTreeSet.isEmpty())
            throw new IllegalStateException("Cannot process task queries with an empty tree set");
        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> nextRequest = size == null ? entryTokenManager.getNextUnallocatedTask() : entryTokenManager.getTaskOfSize(size);
        WorkSchemaNodeTaskSource nextChildSource;
        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> nextChildRequest;
        if (size == null) {
            nextChildSource = Optional.ofNullable(taskSourceTreeSet.first()).orElseThrow();
        } else {
            nextChildSource = taskSourceTreeSet.stream().filter(workSchemaNodeTaskSource -> workSchemaNodeTaskSource.hasTokensOfSize(size)).findFirst().orElseThrow();
        }
        taskSourceTreeSet.remove(nextChildSource);
        nextChildRequest = size == null ? nextChildSource.getTaskRequest() : nextChildSource.getTaskRequest(size);
        taskRequestToInnerRequestMap.put(nextRequest, nextChildRequest);
        innerRequestToSourceMap.put(nextChildRequest, nextChildSource);
        taskSourceTreeSet.add(nextChildSource);
        taskSourceDeque.addLast(nextChildSource);
        return nextRequest;
    }

    protected Deque<WorkSchemaNodeTaskSource> getTaskSourceDeque() {
        return taskSourceDeque;
    }

    @Override
    public void setQueueProcessInterceptor(QueueProcessInterceptor queueProcessInterceptor) {
        super.setQueueProcessInterceptor(queueProcessInterceptor);
        taskSourceSet.forEach(ts -> setQueueProcessInterceptor(queueProcessInterceptor));
    }

    @Override
    public void signalQueueStepBegin() {
        taskSourceSet.forEach(QueueProcessObserver::signalQueueStepBegin);
    }

    @Override
    public void accept(TaskSourceVisitor taskSourceVisitor) {
        taskSourceVisitor.visitSerialNode(this, Set.copyOf(taskSourceSet));
    }

    private class DelegateFunction<T> {

        private final BiFunction<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, T> delegatedFunction;

        private DelegateFunction(BiFunction<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, T> delegatedFunction) {
            this.delegatedFunction = delegatedFunction;
        }

        private T delegateRequestToInnerSource(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
            TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> innerRequest = getInnerRequest(taskRequest);
            WorkSchemaNodeTaskSource workSchemaNodeTaskSource = getWorkSchemaNodeTaskSource(innerRequest);
            return delegatedFunction.apply(workSchemaNodeTaskSource, innerRequest);
        }
    }


}
