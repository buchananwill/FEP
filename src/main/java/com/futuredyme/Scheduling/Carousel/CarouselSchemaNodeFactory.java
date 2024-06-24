package com.futuredyme.Scheduling.Carousel;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.*;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Algorithms.Tessellation.Observer;
import com.futuredyme.Algorithms.Tessellation.ResourceMonitor;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.*;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthGraphAnalysis;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeProviderRoleTypeRequirement;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

/**
 * How do I collect the WorkTaskType components for this Factory, before the auction queue begins to process?
 * FOR EVERY TASK REQUEST:
 * 1. Get the WTT for every child task source.
 * 2. Build the local graph.
 * 3. Sum the existing bandwidths for each source.
 * 4. Update each source with the aggregate bandwidth for that WTT component.
 * */
public class CarouselSchemaNodeFactory extends AbstractSchemaNodeFactory implements ResourceMonitor, CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>  {

    private final Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> assignedWorkers = new HashSet<>();
    private final Carousel carousel;
    private final Set<WorkSchemaNodeTaskSource> taskSources;
    private final CarouselFactoryFeeHandler carouselFactoryFeeHandler = new CarouselFactoryFeeHandler(this);
    private final Map<
            TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>,
            Map<
                    WorkSchemaNodeTaskSource,
                    FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>
                    >
            > flexibleTaskRequestMap = new HashMap<>();
    private final Map<KnowledgeDomain, Set<WorkProjectSeriesFactory>> knowledgeDomainSetMap = new HashMap<>(); // TODO: This field doesn't seem to serve any purpose currently?
    private final Map<KnowledgeDomain, WorkTaskTypeBandwidthToken> knowledgeDomainBandwidthTokenMap = new HashMap<>();
    private final Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>>> carouselTaskNormalTaskMapMap = new HashMap<>();
    private final Set<Observer> observers = new HashSet<>();
    private final TreeSet<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatchTreeSet;
    private final Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatchBackwardsQueue = new ArrayDeque<>();
    private final WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> workerDomainManager;
    private final EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> entryTokenManager;
    private Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatchForwardsQueue = null;

    public CarouselSchemaNodeFactory(Set<WorkSchemaNodeTaskSource> taskSources, Carousel carousel) {
        this.carousel = carousel;
        this.taskSources = taskSources;
        taskBatchTreeSet = new TreeSet<>(TaskBatch.getComparator());
        workerDomainManager = new WorkerDomainManager<>(this);
        entryTokenManager = new CarouselEntryTokenManager(this, taskSources);
    }

    protected Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<WorkSchemaNodeTaskSource, FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>>> getFlexibleTaskRequestMap() {
        return flexibleTaskRequestMap;
    }

    protected Map<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>, Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>>> getCarouselTaskNormalTaskMapMap() {
        return carouselTaskNormalTaskMapMap;
    }

    protected Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> getTaskBatchBackwardsQueue() {
        return taskBatchBackwardsQueue;
    }

    protected Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> getTaskBatchForwardsQueue() {
        return taskBatchForwardsQueue;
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

    public List<WorkProjectSeries> build() {
        return taskSources.stream()
                .map(source -> {
                    if (source instanceof AbstractSchemaNodeFactory concreteDescendant) return concreteDescendant;
                    else return null;
                })
                .filter(Objects::nonNull)
                .map(AbstractSchemaNodeFactory::build)
                .flatMap(List::stream)
                .toList();

    }

    @Override
    public String toString() {
        return "CarouselFactory{" +
                getCarousel().getId() +
                "; " + getCarousel().getCarouselGroup().getKnowledgeLevel().toString() +
                "}";
    }

    public Carousel getCarousel() {
        return carousel;
    }

    @Override
    public List<WorkTaskType> getWorkTaskTypesForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskSourceTaskRequestMap = carouselTaskNormalTaskMapMap.get(taskRequest);
        return taskSourceTaskRequestMap.entrySet().stream()
                .flatMap(entry -> entry.getKey().getWorkTaskTypesForRequest(entry.getValue()).stream())
                .toList();

    }

    @Override
    public double offerFee(CycleWorkerGrouping cycleWorkerGrouping, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
      return carouselFactoryFeeHandler.offerFee(cycleWorkerGrouping, taskRequest);
    }

    @Override
    public CarouselSchemaNodeFactory unboxSource() {
        return this;
    }


    @Override
    public int getTotalTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return carouselTaskNormalTaskMapMap.get(taskRequest)
                .entrySet().stream()
                .map(entry -> entry.getKey().getTotalTaskBandwidth(entry.getValue()))
                .reduce(Integer::sum)
                .orElse(0);

    }

    @Override
    public int getMaxTaskBandwidth(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return carouselTaskNormalTaskMapMap.get(taskRequest)
                .entrySet().stream()
                .map(entry -> entry.getKey().getMaxTaskBandwidth(entry.getValue()))
                .reduce(Integer::sum)
                .orElse(0);
    }



    @Override
    public List<WorkProjectSeriesFactory> getNodeLinks() {
        return taskSources.stream()
                .map(TaskSource::getNodeLinks)
                .flatMap(List::stream)
                .toList();
//        cycleFactoriesList.add(this);
//        return cycleFactoriesList;
    }

    @Override
    public List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedTokenList() {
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
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        super.receiveWorkerGrouping(workerGrouping, taskRequest);
        CycleWorkerGrouping cycleWorkerGrouping = workerGrouping.unboxWorkerGrouping(taskRequest);

        TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch = taskBatchForwardsQueue.poll();
        taskBatchBackwardsQueue.push(taskBatch);

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> cycleFactoryEntryTokenMap = carouselTaskNormalTaskMapMap.get(taskRequest);

        Set<WorkSchemaNodeTaskSource> cycleFactories = cycleFactoryEntryTokenMap.keySet();

        Map<WorkSchemaNodeTaskSource, FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> flexibleEntryTokens = flexibleTaskRequestMap.get(taskRequest);

        boolean checkForFlexi = flexibleEntryTokens != null;

        for (WorkSchemaNodeTaskSource workProjectSeriesFactory : cycleFactories) {

            Optional<FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> optionalCycleFactoryFlexibleEntryToken = Optional.empty();
            if (checkForFlexi) {
                optionalCycleFactoryFlexibleEntryToken = Optional.ofNullable(flexibleEntryTokens.get(workProjectSeriesFactory));
            }
            if (optionalCycleFactoryFlexibleEntryToken.isPresent()) {
                    CycleSubspanGroup optimalGroup = optionalCycleFactoryFlexibleEntryToken.get().getOptimalGroup(cycleWorkerGrouping.getCycleSubspanGroup());
                    workProjectSeriesFactory.receiveWorkerGrouping(new CycleWorkerGrouping(optimalGroup), optionalCycleFactoryFlexibleEntryToken.get().getTaskRequest());
            } else {
                workProjectSeriesFactory.receiveWorkerGrouping(workerGrouping, taskRequest);
            }
        }
        assignedWorkers.addAll(workerGrouping.getWorkers());
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch = taskBatchBackwardsQueue.poll();
        taskBatchForwardsQueue.push(taskBatch);

        Set<WorkSchemaNodeTaskSource> cycleFactories = carouselTaskNormalTaskMapMap.get(taskRequest).keySet();

        Map<WorkSchemaNodeTaskSource, FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> flexibleEntryTokens = flexibleTaskRequestMap.get(taskRequest);

        boolean checkForFlexi = flexibleEntryTokens != null;

        for (WorkSchemaNodeTaskSource workProjectSeriesFactory : cycleFactories) {
            TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryEntryToken = retrieveTaskRequest(taskRequest, workProjectSeriesFactory);
            Optional<FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> optionalCycleFactoryFlexibleEntryToken = Optional.empty();
            if (checkForFlexi) {
                optionalCycleFactoryFlexibleEntryToken = Optional.ofNullable(flexibleEntryTokens.get(workProjectSeriesFactory));
            }
            if (optionalCycleFactoryFlexibleEntryToken.isPresent()) {
                CycleWorkerGrouping cycleWorkerGrouping = workerGrouping.unboxWorkerGrouping(taskRequest);
                CycleSubspanGroup optimalGroup = optionalCycleFactoryFlexibleEntryToken.get().getOptimalGroup(cycleWorkerGrouping.getCycleSubspanGroup());
                workProjectSeriesFactory.recallWorkerGrouping(new CycleWorkerGrouping(optimalGroup), optionalCycleFactoryFlexibleEntryToken.get().getTaskRequest());

            } else {
                workProjectSeriesFactory.recallWorkerGrouping(workerGrouping, cycleFactoryEntryToken);
            }
        }
        super.recallWorkerGrouping(workerGrouping, taskRequest);
        assignedWorkers.removeAll(workerGrouping.getWorkers());
    }

    @Override
    protected CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> getCanTessellate() {
        return this;
    }

    @Override
    public WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerDomainManager() {
        return workerDomainManager;
    }

    @Override
    protected EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getEntryTokenManager() {
        return this.entryTokenManager;
    }

    @Override
    public void update() {
        // Move token manager in so the abstract factory can do this?
        notifyFullStack();
    }

    @Override
    public TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> getTaskRequest() {
        return processTaskRequestQuery(null);
    }

    @Override
    public TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> getTaskRequest(Integer size) {
        return processTaskRequestQuery(size);
    }

    private void recordMatchingTaskRequests(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        int sizeOfThisToken = taskRequest.getEntryTokenSize();
        if (getBoxConstrainingCycle()==null) throw new IllegalStateException("Cannot process this method without a box - need to know nesting.");

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> fullSizeTaskRequestMap = taskSources.stream().filter(
                        cycleFactory -> cycleFactory.hasTokensOfSize(sizeOfThisToken)
                )
                .collect(Collectors.toMap(
                        cycleFactory -> cycleFactory,
                        cycleFactory -> cycleFactory.getTaskRequest(sizeOfThisToken)
                ));

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> completeTaskRequestMap = new HashMap<>(fullSizeTaskRequestMap);

        if (sizeOfThisToken > 1) {
            Set<WorkSchemaNodeTaskSource> workProjectSeriesFactoryHashSet = new HashSet<>(taskSources);
            workProjectSeriesFactoryHashSet.removeAll(fullSizeTaskRequestMap.keySet());
            if (!workProjectSeriesFactoryHashSet.isEmpty()) {
                ArrayDeque<WorkSchemaNodeTaskSource> workProjectSeriesFactoryArrayDeque = new ArrayDeque<>(workProjectSeriesFactoryHashSet);
                while (!workProjectSeriesFactoryArrayDeque.isEmpty()) {
                    WorkSchemaNodeTaskSource poll = workProjectSeriesFactoryArrayDeque.poll();
                    TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> largestUnallocatedTask = poll.getTaskRequest();

                    FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryFlexibleEntryToken = new FlexibleEntryToken<>(sizeOfThisToken, largestUnallocatedTask);
                    TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryTaskRequest = new TaskRequest<>(poll, cycleFactoryFlexibleEntryToken);
                    flexibleTaskRequestMap.computeIfAbsent(taskRequest, k -> new HashMap<>()).put(poll, cycleFactoryFlexibleEntryToken);

                    completeTaskRequestMap.put(poll, cycleFactoryTaskRequest);
                }
            }
        }

        TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryTaskBatch = new TaskBatch<>(completeTaskRequestMap.values(), getBoxConstrainingCycle().getDegreeOfNesting(), sizeOfThisToken);
        taskBatchTreeSet.add(cycleFactoryTaskBatch);

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokenCycleFactoryMap = completeTaskRequestMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue
        ));
        carouselTaskNormalTaskMapMap.put(taskRequest, entryTokenCycleFactoryMap);

    }



    private TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> retrieveTaskRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> carouselTaskRequest, WorkSchemaNodeTaskSource workProjectSeriesFactory) {
        return carouselTaskNormalTaskMapMap.get(carouselTaskRequest).get(workProjectSeriesFactory);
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

    protected TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> processTaskRequestQuery(Integer size) {
        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> task;
        if (size == null) {
            task = getEntryTokenManager().getNextUnallocatedTask();
        } else {
            if (!this.hasTokensOfSize(size))
                throw new IllegalArgumentException("No tokens of this size: " + size);
            task = getEntryTokenManager().getTaskOfSize(size);
        }
        recordMatchingTaskRequests(task);
        updateWorkTaskTypeGraphComponents(task);
        return task;
    }

    private void updateWorkTaskTypeGraphComponents(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> task) {
        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskRequestMap = carouselTaskNormalTaskMapMap.get(task);
        Map<WorkSchemaNodeTaskSource, Map<WorkTaskType, Long>> sourceToTypesMap = new HashMap<>();
        for (Map.Entry<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> workSchemaNodeTaskSourceTaskRequestEntry : taskRequestMap.entrySet()) {
            WorkSchemaNodeTaskSource source = workSchemaNodeTaskSourceTaskRequestEntry.getKey();
            TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> request = workSchemaNodeTaskSourceTaskRequestEntry.getValue();
            Map<WorkTaskType, Long> collect = source.getWorkTaskTypesForRequest(request).stream().collect(Collectors.groupingBy(
                    k -> k,
                    Collectors.counting()
            ));
            sourceToTypesMap.put(source, collect);
        }
        Set<WorkTaskType> localWorkTaskTypeSet = sourceToTypesMap.values().stream().map(Map::keySet).flatMap(Set::stream)
                .collect(Collectors.toSet());
        List<WorkTaskTypeProviderRoleTypeRequirement> list = localWorkTaskTypeSet.stream().map(WorkTaskType::getWorkTaskTypeProviderRoleTypeRequirements)
                .flatMap(List::stream)
                .toList();
        if (list.size() > 1) throw new IllegalArgumentException("Multiple provider role types not yet supported by this operation.");
        Map<WorkTaskType, Long> overallCountMap = new HashMap<>();
        for (WorkTaskType workTaskType : localWorkTaskTypeSet) {
            sourceToTypesMap.values().stream().map(map -> map.get(workTaskType))
                    .filter(Objects::nonNull)
                    .forEach(longFound -> overallCountMap.merge(workTaskType, longFound, Long::sum));
        }
        ProviderRoleType providerTypeHack = getProviderTypeHack(localWorkTaskTypeSet);
        WorkTaskTypeBandwidthGraphAnalysis workTaskTypeBandwidthGraphAnalysis = new WorkTaskTypeBandwidthGraphAnalysis(localWorkTaskTypeSet, providerTypeHack);
        Map<Set<WorkTaskType>, List<WorkTaskType>> componentToTypeListMap = localWorkTaskTypeSet.stream().collect(Collectors.groupingBy(workTaskTypeBandwidthGraphAnalysis::getWorkTaskTypeSet));
        Map<Set<WorkTaskType>, Long> overallBandwidthPerComponentMap = new HashMap<>();
        for (Map.Entry<Set<WorkTaskType>, List<WorkTaskType>> setListEntry : componentToTypeListMap.entrySet()) {
            Set<WorkTaskType> workTaskTypeSet = setListEntry.getKey();
            List<WorkTaskType> listOfLocalMembers = setListEntry.getValue();
            Long localTotalThisComponent = listOfLocalMembers.stream().map(overallCountMap::get).reduce(Long::sum).orElse(0L);
            overallBandwidthPerComponentMap.put(workTaskTypeSet, localTotalThisComponent);
        }

        Map<WorkTaskType, Integer> bandwidthPerWorkTaskTypeMap = localWorkTaskTypeSet.stream().collect(Collectors.toMap(
                workTaskType -> workTaskType,
                workTaskType -> (overallBandwidthPerComponentMap.get(workTaskTypeBandwidthGraphAnalysis.getWorkTaskTypeSet(workTaskType))).intValue()
        ));

        for (Map.Entry<WorkSchemaNodeTaskSource, Map<WorkTaskType, Long>> workSchemaNodeTaskSourceMapEntry : sourceToTypesMap.entrySet()) {
            WorkSchemaNodeTaskSource nodeForUpdatingWorkTaskTypeBandwidth = workSchemaNodeTaskSourceMapEntry.getKey();
           nodeForUpdatingWorkTaskTypeBandwidth.setWorkTaskTypeBandwidthsForRequest(taskRequestMap.get(nodeForUpdatingWorkTaskTypeBandwidth), bandwidthPerWorkTaskTypeMap);
        }


    }

    // TODO Add requirements to the WorkTaskTypes so they hve embedded data about what provider roles types they need.
    private ProviderRoleType getProviderTypeHack(Set<WorkTaskType> localWorkTaskTypeSet) {
        return localWorkTaskTypeSet.stream().map(WorkTaskType::getProviderRoleTypeWorkTaskTypeSuitabilities)
                .flatMap(Collection::stream)
                .map(ProviderRoleTypeWorkTaskTypeSuitability::getEntityC)
                .findAny()
                .orElseThrow();
    }

    protected void initTaskBatchForwardsQueue() {
        taskBatchForwardsQueue= new ArrayDeque<>(taskBatchTreeSet);
    }

    public Set<WorkProjectSeriesFactory> getFactories() {
        return new HashSet<>(getNodeLinks());
    }

    @Override
    public Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getShape() {
        return Set.copyOf(assignedWorkers);
    }

    @Override
    public int getSize() {
        return assignedWorkers.size();
    }

    @Override
    public boolean getCompletedStatus() {
        return getEntryTokenManager().hasNoPendingTokens() && getEntryTokenManager().peekUnusedTokenQueue().isEmpty();
    }

    @Override
    public boolean overlaps(CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> otherTessellatable) {
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> shape = otherTessellatable.getShape();
        return getShape().stream().anyMatch(shape::contains);
    }

    @Override
    public Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        Set<WorkProjectSeriesNodeLink> serviceProductSeriesNodeLinks = new HashSet<>();
        taskSources.stream().map(cycleFactory -> {
                    if (cycleFactory instanceof AbstractSchemaNodeFactory concreteDescendant)
                        return concreteDescendant.establishQueueTreeNodeLink(cycleSubspanGroup, queueTreeNode);
                    else return null;
                })
                .filter(Objects::nonNull)
                .forEach(serviceProductSeriesNodeLinks::addAll);
        return serviceProductSeriesNodeLinks;
    }
}
