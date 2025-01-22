package com.futuredyme.Scheduling.TaskSources.Factories.Carousel;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.GenericWorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.QueueTree.QueueProcessInterceptor;
import com.futuredyme.Algorithms.QueueTree.QueueProcessObserver;
import com.futuredyme.Algorithms.Tessellation.Observer;
import com.futuredyme.Algorithms.Tessellation.ResourceMonitor;
import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectAssignment;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Artifacts.FlexibleEntryToken;
import com.futuredyme.Scheduling.TaskSources.Factories.AbstractSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Managers.AggregateCycleTessellatable;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.TaskSources.Interfaces.TaskSourceVisitor;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * How do I collect the WorkType components for this Factory, before the auction queue begins to process?
 * FOR EVERY TASK REQUEST:
 * 1. Get the WT for every child task source.
 * 2. Build the local graph.
 * 3. Sum the existing bandwidths for each source.
 * 4. Update each source with the aggregate bandwidth for that WT component.
 * */
public class CarouselSchemaNodeFactory extends AbstractSchemaNodeFactory implements ResourceMonitor  {

    private final AggregateCycleTessellatable tessellatable = new AggregateCycleTessellatable();
    private final Set<WorkSchemaNodeTaskSource> taskSources;
    private final CarouselFactoryFeeManager carouselFactoryFeeManager = new CarouselFactoryFeeManager(this, this::getAllocationContext);
    private final Map<
            TaskRequest<WorkProjectFactory, CycleWorkerGrouping>,
            Map<
                    WorkSchemaNodeTaskSource,
                    FlexibleEntryToken<WorkProjectFactory, CycleWorkerGrouping>
                    >
            > flexibleTaskRequestMap = new HashMap<>();
    private final Map<TaskRequest<WorkProjectFactory, CycleWorkerGrouping>, Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectFactory, CycleWorkerGrouping>>> outerTaskToMiddleWareTaskMap = new HashMap<>();
    private final Set<Observer> observers = new HashSet<>();
    private final WorkerDomainManager<WorkProjectFactory, CycleWorkerGrouping> workerDomainManager;
    private final EntryTokenManager<WorkProjectFactory, CycleWorkerGrouping> entryTokenManager;

    public CarouselSchemaNodeFactory(Set<WorkSchemaNodeTaskSource> taskSources, WorkSchemaNodeDto workSchemaNode, SchedulingContext schedulingContext) {
        super(workSchemaNode, schedulingContext);
        this.taskSources = taskSources;

        shareWorkTypeMapWithDescendants(taskSources, getWorkTypeIndexBandwidthMapForTaskRequest());

        workerDomainManager = new GenericWorkerDomainManager<>(this);
        entryTokenManager = new AggregatingEntryTokenManager(this, taskSources);
    }

    @Override
    public void setWorkTypeBandwidthMap(Map<TaskRequest<WorkProjectFactory, CycleWorkerGrouping>, Map<Integer, Integer>> workTypeIndexToBandwidthMap) {
        super.setWorkTypeBandwidthMap(workTypeIndexToBandwidthMap);
        shareWorkTypeMapWithDescendants(taskSources, workTypeIndexToBandwidthMap);
    }

    private void shareWorkTypeMapWithDescendants(Set<WorkSchemaNodeTaskSource> taskSources, Map<TaskRequest<WorkProjectFactory, CycleWorkerGrouping>, Map<Integer, Integer>> workTypeBandwidthMap) {
        for (WorkSchemaNodeTaskSource taskSource : taskSources) {
            taskSource.setWorkTypeBandwidthMap(workTypeBandwidthMap);
        }
    }

    protected Map<TaskRequest<WorkProjectFactory, CycleWorkerGrouping>, Map<WorkSchemaNodeTaskSource, FlexibleEntryToken<WorkProjectFactory, CycleWorkerGrouping>>> getFlexibleTaskRequestMap() {
        return flexibleTaskRequestMap;
    }

    protected Map<TaskRequest<WorkProjectFactory, CycleWorkerGrouping>, Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectFactory, CycleWorkerGrouping>>> getOuterTaskToMiddleWareTaskMap() {
        return outerTaskToMiddleWareTaskMap;
    }






    @Override
    public void addObserver(Observer o) {
        observers.add(o);
    }

    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyFullStack() {
        observers.forEach(Observer::update);
    }

    @Override
    public String toString() {
        return "CarouselFactory{" +

                "}";
    }

    @Override
    public List<Integer> getWorkTypeZeroIndicesForRequest(TaskRequest<WorkProjectFactory, CycleWorkerGrouping> taskRequest) {
        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectFactory, CycleWorkerGrouping>> taskSourceTaskRequestMap = outerTaskToMiddleWareTaskMap.get(taskRequest);
        return taskSourceTaskRequestMap.entrySet().stream()
                .flatMap(entry -> entry.getKey().getWorkTypeZeroIndicesForRequest(entry.getValue()).stream())
                .toList();

    }

    @Override
    public double offerFee(CycleWorkerGrouping cycleWorkerGrouping, TaskRequest<WorkProjectFactory, CycleWorkerGrouping> taskRequest) {
      return carouselFactoryFeeManager.offerFee(cycleWorkerGrouping, taskRequest);
    }

    @Override
    public CarouselSchemaNodeFactory unboxSource() {
        return this;
    }


    @Override
    public int getTotalTaskBandwidth(TaskRequest<WorkProjectFactory, CycleWorkerGrouping> taskRequest) {
        return outerTaskToMiddleWareTaskMap.get(taskRequest)
                .entrySet().stream()
                .map(entry -> entry.getKey().getTotalTaskBandwidth(entry.getValue()))
                .reduce(Integer::sum)
                .orElse(0);

    }

    @Override
    public int getMaxTaskBandwidth(TaskRequest<WorkProjectFactory, CycleWorkerGrouping> taskRequest) {
        int maxAssetClassBandwidth = Math.toIntExact(getWorkTypeZeroIndicesForRequest(taskRequest)
                .stream()
                .map(wtt -> getAllocationContext().getAssetClassificationZeroIndexForWorkTypeIndex(wtt))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .values().stream()
                .reduce(Math::max)
                .orElse(0L));

        int maxPartyClassBandwidth = Math.toIntExact(getWorkTypeZeroIndicesForRequest(taskRequest)
                .stream()
                .map(wtt -> getAllocationContext().getPartyClassificationZeroIndexForWorkTypeIndex(wtt))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .values().stream()
                .reduce(Math::max)
                .orElse(0L));

        return Math.max(maxAssetClassBandwidth, maxPartyClassBandwidth);
    }



    @Override
    public List<WorkProjectFactory> getNodeLinks() {
        return taskSources.stream()
                .map(TaskSource::getNodeLinks)
                .flatMap(List::stream)
                .toList();
    }

    @Override
    public List<EntryToken<WorkProjectFactory, CycleWorkerGrouping>> getUnusedTokenList() {
        return this.entryTokenManager.peekUnusedTokenQueue();
    }

    // TODO Pull this method up?
    @Override
    public void setAllocationCostFunctionGenerator(AllocationCostFunctionGenerator allocationCostFunctionGenerator) {
        taskSources.forEach(cycleFactory -> {
            if (cycleFactory instanceof AbstractSchemaNodeFactory concreteDescendant)
                concreteDescendant.setAllocationCostFunctionGenerator(allocationCostFunctionGenerator);
        });
    }



    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<WorkProjectFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectFactory, CycleWorkerGrouping> taskRequest) {
        super.receiveWorkerGrouping(workerGrouping, taskRequest);
        CycleWorkerGrouping cycleWorkerGrouping = workerGrouping.unboxWorkerGrouping(taskRequest);

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectFactory, CycleWorkerGrouping>> definitelyATaskRequestMap = outerTaskToMiddleWareTaskMap.get(taskRequest);

        Set<WorkSchemaNodeTaskSource> cycleFactories = definitelyATaskRequestMap.keySet();

        Map<WorkSchemaNodeTaskSource, FlexibleEntryToken<WorkProjectFactory, CycleWorkerGrouping>> flexibleEntryTokens = flexibleTaskRequestMap.get(taskRequest);

        boolean checkForFlexi = flexibleEntryTokens != null;

        for (WorkSchemaNodeTaskSource workProjectFactory : cycleFactories) {

            Optional<FlexibleEntryToken<WorkProjectFactory, CycleWorkerGrouping>> optionalCycleFactoryFlexibleEntryToken = Optional.empty();
            if (checkForFlexi) {
                optionalCycleFactoryFlexibleEntryToken = Optional.ofNullable(flexibleEntryTokens.get(workProjectFactory));
            }
            if (optionalCycleFactoryFlexibleEntryToken.isPresent()) {
                    CycleSubspanGroupIndexDto optimalGroup = optionalCycleFactoryFlexibleEntryToken.get().getOptimalGroup(cycleWorkerGrouping.getCycleSubspanGroupIndexDto());
                    workProjectFactory.receiveWorkerGrouping(new CycleWorkerGrouping(optimalGroup), optionalCycleFactoryFlexibleEntryToken.get().getTaskRequest());
            } else {
                workProjectFactory.receiveWorkerGrouping(workerGrouping, taskRequest);
            }
        }
        tessellatable.getAssignedWorkers().addAll(workerGrouping.getWorkers());
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkProjectFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectFactory, CycleWorkerGrouping> outerTaskRequest) {

        Set<WorkSchemaNodeTaskSource> cycleFactories = outerTaskToMiddleWareTaskMap.get(outerTaskRequest).keySet();

        Map<WorkSchemaNodeTaskSource, FlexibleEntryToken<WorkProjectFactory, CycleWorkerGrouping>> flexibleEntryTokens = flexibleTaskRequestMap.get(outerTaskRequest);

        boolean checkForFlexi = flexibleEntryTokens != null;

        for (WorkSchemaNodeTaskSource taskSource : cycleFactories) {
            TaskRequest<WorkProjectFactory, CycleWorkerGrouping> definitelyATaskRequest = retrieveMiddleWareTaskRequest(outerTaskRequest, taskSource);
            Optional<FlexibleEntryToken<WorkProjectFactory, CycleWorkerGrouping>> optionalCycleFactoryFlexibleEntryToken = Optional.empty();
            if (checkForFlexi) {
                optionalCycleFactoryFlexibleEntryToken = Optional.ofNullable(flexibleEntryTokens.get(taskSource));
            }
            if (optionalCycleFactoryFlexibleEntryToken.isPresent()) {
                CycleWorkerGrouping cycleWorkerGrouping = workerGrouping.unboxWorkerGrouping(outerTaskRequest);
                CycleSubspanGroupIndexDto optimalGroup = optionalCycleFactoryFlexibleEntryToken.get().getOptimalGroup(cycleWorkerGrouping.getCycleSubspanGroupIndexDto());
                taskSource.recallWorkerGrouping(new CycleWorkerGrouping(optimalGroup), optionalCycleFactoryFlexibleEntryToken.get().getTaskRequest());

            } else {
                taskSource.recallWorkerGrouping(workerGrouping, definitelyATaskRequest);
            }
        }
        super.recallWorkerGrouping(workerGrouping, outerTaskRequest);
        tessellatable.getAssignedWorkers().removeAll(workerGrouping.getWorkers());
    }

    @Override
    protected Set<Worker<WorkProjectFactory, CycleWorkerGrouping>> getCanTessellate() {
        return tessellatable.getShape();
    }

    @Override
    public WorkerDomainManager<WorkProjectFactory, CycleWorkerGrouping> getWorkerDomainManager() {
        return workerDomainManager;
    }

    @Override
    protected EntryTokenManager<WorkProjectFactory, CycleWorkerGrouping> getEntryTokenManager() {
        return this.entryTokenManager;
    }

    @Override
    public void update() {
        // Move token manager in so the abstract factory can do this?
        notifyFullStack();
    }

    private void recordMatchingTaskRequests(TaskRequest<WorkProjectFactory, CycleWorkerGrouping> taskRequest) {
        int sizeOfThisToken = taskRequest.getEntryTokenSize();
        if (getBoxConstrainingCycle()==null) throw new IllegalStateException("Cannot process this method without a box - need to know nesting.");

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectFactory, CycleWorkerGrouping>> fullSizeTaskRequestMap = taskSources.stream().filter(
                        cycleFactory -> cycleFactory.hasTokensOfSize(sizeOfThisToken)
                )
                .collect(Collectors.toMap(
                        cycleFactory -> cycleFactory,
                        cycleFactory -> cycleFactory.getTaskRequest(sizeOfThisToken)
                ));

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectFactory, CycleWorkerGrouping>> completeTaskRequestMap = new HashMap<>(fullSizeTaskRequestMap);

        // How do I get from the Outer task request to the original task request?
        if (sizeOfThisToken > 1) {
            Set<WorkSchemaNodeTaskSource> workProjectFactoryHashSet = new HashSet<>(taskSources);
            workProjectFactoryHashSet.removeAll(fullSizeTaskRequestMap.keySet());
            if (!workProjectFactoryHashSet.isEmpty()) {
                ArrayDeque<WorkSchemaNodeTaskSource> workProjectFactoryArrayDeque = new ArrayDeque<>(workProjectFactoryHashSet);
                while (!workProjectFactoryArrayDeque.isEmpty()) {
                    WorkSchemaNodeTaskSource poll = workProjectFactoryArrayDeque.poll();
                    TaskRequest<WorkProjectFactory, CycleWorkerGrouping> originalRequest = poll.getTaskRequest();

                    FlexibleEntryToken<WorkProjectFactory, CycleWorkerGrouping> cycleFactoryFlexibleEntryToken = new FlexibleEntryToken<>(sizeOfThisToken, originalRequest);
                    TaskRequest<WorkProjectFactory, CycleWorkerGrouping> flexibleTaskRequest = new TaskRequest<>(poll, cycleFactoryFlexibleEntryToken);
                    flexibleTaskRequestMap.computeIfAbsent(taskRequest, k -> new HashMap<>()).put(poll, cycleFactoryFlexibleEntryToken);

                    completeTaskRequestMap.put(poll, flexibleTaskRequest);
                }
            }
        }

        /*
        * 1. The complete task map contains full size requests, and flexible requests.
        * 2. The flexible token contains the original request.
        * 3. To get the original request, we need the flexible token.
        * */



        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectFactory, CycleWorkerGrouping>> taskSourceTaskRequestMap = completeTaskRequestMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue
        ));
        outerTaskToMiddleWareTaskMap.put(taskRequest, taskSourceTaskRequestMap);

    }



    private TaskRequest<WorkProjectFactory, CycleWorkerGrouping> retrieveMiddleWareTaskRequest(TaskRequest<WorkProjectFactory, CycleWorkerGrouping> outerTaskRequest, WorkSchemaNodeTaskSource taskSource) {
        return outerTaskToMiddleWareTaskMap.get(outerTaskRequest).get(taskSource);
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return taskSources.stream().anyMatch(cycleFactory -> cycleFactory.hasTokensOfSize(tokenSize));
    }

    @Override
    public int getMaxUnallocatedTokenSize() {
        return super.getMaxUnallocatedTokenSize();

    }

    @Override
    public void setBoxToConstrainCycle(NoOverlapDomainBox boxToConstrainCycle) {
        super.setBoxToConstrainCycle(boxToConstrainCycle);
        for (WorkSchemaNodeTaskSource taskSource : taskSources) {
                taskSource.setBoxToConstrainCycle(null); // Trying the algorithm with the Carousel taking full responsibility for the constraining box checks.
                taskSource.setResourceMonitor(this);

        }
    }

    protected TaskRequest<WorkProjectFactory, CycleWorkerGrouping> processTaskRequestQuery(Integer size) {
        TaskRequest<WorkProjectFactory, CycleWorkerGrouping> task;
        if (size == null) {
            task = getEntryTokenManager().getNextUnallocatedTask();
        } else {
            if (!this.hasTokensOfSize(size))
                throw new IllegalArgumentException("No tokens of this size: " + size);
            task = getEntryTokenManager().getTaskOfSize(size);
        }
        recordMatchingTaskRequests(task);
        aggregateTaskRequestBandwidths(task);
        return task;
    }

    private void aggregateTaskRequestBandwidths(TaskRequest<WorkProjectFactory, CycleWorkerGrouping> task) {
        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectFactory, CycleWorkerGrouping>> workSchemaNodeTaskSourceTaskRequestMap = outerTaskToMiddleWareTaskMap.get(task);
        Map<TaskRequest<WorkProjectFactory, CycleWorkerGrouping>, Map<Integer, Integer>> taskRequestToBandwidthMap = getWorkTypeIndexBandwidthMapForTaskRequest();
        Map<Integer, Integer> aggregateMap = taskRequestToBandwidthMap.computeIfAbsent(task, k -> new HashMap<>());
        Map<WorkSchemaNodeTaskSource, FlexibleEntryToken<WorkProjectFactory, CycleWorkerGrouping>> workSchemaNodeTaskSourceFlexibleEntryTokenMap = flexibleTaskRequestMap.get(task);

        Function<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectFactory, CycleWorkerGrouping>> middlewareToOriginalRequestFunction = (source -> {
            TaskRequest<WorkProjectFactory, CycleWorkerGrouping> middleWareTaskRequest = retrieveMiddleWareTaskRequest(task, source);
        FlexibleEntryToken<WorkProjectFactory, CycleWorkerGrouping> flexibleTokenOrNull = workSchemaNodeTaskSourceFlexibleEntryTokenMap == null ? null : workSchemaNodeTaskSourceFlexibleEntryTokenMap.get(source);
        return flexibleTokenOrNull == null ? middleWareTaskRequest : flexibleTokenOrNull.getTaskRequest();
        });

        // First aggregate all the values.
        for (WorkSchemaNodeTaskSource source : workSchemaNodeTaskSourceTaskRequestMap.keySet()) {
            TaskRequest<WorkProjectFactory, CycleWorkerGrouping> taskRequest = middlewareToOriginalRequestFunction.apply(source);
            Map<Integer, Integer> taskTypeIntegerMap = taskRequestToBandwidthMap.get(taskRequest);
            if (taskTypeIntegerMap == null) {
                throw new IllegalStateException("How is null?");
            }
            for (Map.Entry<Integer, Integer> workTypeIntegerEntry : taskTypeIntegerMap.entrySet()) {
                Integer baselineValue = workTypeIntegerEntry.getValue();
                aggregateMap.compute(workTypeIntegerEntry.getKey(), (k, v) -> v == null ? baselineValue : v + baselineValue);
            }
        }

        // Then replace everyone's map with the aggregate map.
        for (WorkSchemaNodeTaskSource value : workSchemaNodeTaskSourceTaskRequestMap.keySet()) {
            TaskRequest<WorkProjectFactory, CycleWorkerGrouping> taskRequest = middlewareToOriginalRequestFunction.apply(value);
            taskRequestToBandwidthMap.put(taskRequest, aggregateMap);
        }
    }


    @Override
    public int getTotalExpectedAllocationVolume() {
        return taskSources.stream()
                .map(WorkSchemaNodeTaskSource::getTotalExpectedAllocationVolume)
                .reduce(Integer::sum)
                .orElse(0);
    }

    @Override
    public List<WorkProjectAssignment> mapToAssignment(BiFunction<WorkProjectFactory, com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto, WorkProjectAssignment> assignmentMapper) {
        return taskSources.stream().map(source -> source.mapToAssignment(assignmentMapper)).flatMap(List::stream).toList();
    }


    public Set<WorkProjectFactory> getFactories() {
        return new HashSet<>(getNodeLinks());
    }

    @Override
    public void setQueueProcessInterceptor(QueueProcessInterceptor queueProcessInterceptor) {
        super.setQueueProcessInterceptor(queueProcessInterceptor);
        taskSources.forEach(ts -> ts.setQueueProcessInterceptor(queueProcessInterceptor));
    }

    @Override
    public void signalQueueStepBegin() {
        taskSources.forEach(QueueProcessObserver::signalQueueStepBegin);
    }

    @Override
    public void accept(TaskSourceVisitor taskSourceVisitor) {
        taskSourceVisitor.visitCarouselNode(this, Set.copyOf(taskSources));
    }
}
