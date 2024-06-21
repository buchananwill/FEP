package com.futuredyme.EducationScheduling.Carousel;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.*;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Algorithms.Tessellation.Observer;
import com.futuredyme.Algorithms.Tessellation.ResourceMonitor;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Cycle.*;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// TODO Handle the case where no students have selected a certain elective.
public class CarouselSchemaNodeFactory extends AbstractSchemaNodeFactory implements ResourceMonitor, CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>  {

    private final Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> assignedWorkers = new HashSet<>();
    private final Carousel carousel;
    private final Set<WorkSchemaNodeTaskSource> taskSources;
    private final Map<
            TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>,
            Map<
                    TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>,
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
    private final EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping> entryTokenManager = new GenericEntryTokenManager<>(this);
    private Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatchForwardsQueue = null;


    @Deprecated // Todo: remove usage of this constructor.
    public CarouselSchemaNodeFactory(Carousel carousel, WorkProjectSeriesCache cycleCache, TimetableQuery queryEngine, Schedule schedule) {
        this.taskSources = extractSchemasOnCarousel(carousel)
                .filter(Objects::nonNull)
                .map(serviceProductSeriesSchema -> new WorkProjectSeriesFactory(serviceProductSeriesSchema, cycleCache, queryEngine, schedule))
                .collect(Collectors.toSet());
        taskBatchTreeSet = new TreeSet<>(TaskBatch.getComparator());
        this.carousel = carousel;

//        mapKnowledgeDomainsToFactorySets();
        updateFactoryBandwidthFromSubscribersPerKnowledgeDomain();
        workerDomainManager = new WorkerDomainManager<>(this);
        initEntryTokens();
    }

    public CarouselSchemaNodeFactory(Set<WorkSchemaNodeTaskSource> taskSources, Carousel carousel) {
        this.carousel = carousel;
        this.taskSources = taskSources;
        taskBatchTreeSet = new TreeSet<>(TaskBatch.getComparator());
        workerDomainManager = new WorkerDomainManager<>(this);
        initEntryTokens();
    }

    private Stream<WorkProjectSeriesSchema> extractSchemasOnCarousel(Carousel carousel) {
        return carousel.getWorkProjectSeriesSchemas().stream()
                        .filter(workProjectSeriesSchema -> carousel.getSubscribers().stream()
                                .anyMatch(carouselOrderItem -> carouselOrderItem.isActive() && carouselOrderItem
                                        .getWorkProjectSeriesSchema().equals(workProjectSeriesSchema)));

    }

    private void updateFactoryBandwidthFromSubscribersPerKnowledgeDomain() {
    /*  // TODO re-implement this using the GraphComponent approach.
        for (WorkProjectSeriesFactory workProjectSeriesFactory : taskSources) {
            KnowledgeDomain knowledgeDomain = workProjectSeriesFactory.getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeDomain();
            WorkTaskTypeBandwidthToken bandwidthPerServiceProductCategory = this.knowledgeDomainBandwidthTokenMap.computeIfAbsent(
                    knowledgeDomain,
                    k-> carousel.getBandwidthPerKnowledgeDomain(knowledgeDomain)
            );
            workProjectSeriesFactory.setWorkTaskTypeBandwidthToken(bandwidthPerServiceProductCategory);
        }
     */
    }


    private void initEntryTokens() {
        List<LinkedList<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>>> tokenListList = taskSources.stream()
                .map(TaskSource::getUnusedTokenList)
                .map(LinkedList::new)
                .peek(list -> list.sort((token1, token2) -> token2.size() - token1.size()))
                .toList();
        List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokenList = new ArrayList<>();
        boolean listsHaveTokens = true;
        while (listsHaveTokens) {
            listsHaveTokens = false;
            int largestTokenSize = 0;
            for (LinkedList<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokens : tokenListList) {
                if (entryTokens.isEmpty())continue;
                EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping> entryToken = entryTokens.get(0);
                largestTokenSize = Math.max(entryToken.size(), largestTokenSize);
            }
            if (largestTokenSize > 0) {
                listsHaveTokens = true;
                entryTokenList.add(new EntryToken<>(largestTokenSize));
            }
        }
        getEntryTokenManager().addAll(entryTokenList);
    }

    @Override
    public void addObserver(Observer o) {
        observers.add(o);
    }

//    private void mapKnowledgeDomainsToFactorySets() {
//        for (WorkProjectSeriesFactory workProjectSeriesFactory : cycleFactories) {
//            KnowledgeDomain knowledgeDomain = workProjectSeriesFactory.getWorkProjectSeriesSchema().getWorkTaskType().getKnowledgeDomain();
//            knowledgeDomainSetMap.computeIfAbsent(knowledgeDomain, k -> new HashSet<>()).add(workProjectSeriesFactory);
//        }
//    }

    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyFullStack() {
        observers.forEach(Observer::update);
    }


    // Do these two methods need a common interface?
    public List<WorkProjectSeries> build() {
           return buildCarouselCycles();
    }

    public List<WorkProjectSeries> buildCarouselCycles() {
        return taskSources.stream()
                .map(source -> {
                    if (source instanceof WorkProjectSeriesFactory baseFactory) return List.of(baseFactory.build());
                    if (source instanceof CarouselSchemaNodeFactory carouselInStream)
                        return carouselInStream.buildCarouselCycles();
                    else return new ArrayList<WorkProjectSeries>();
                })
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
    public Set<WorkTaskType> getWorkTaskTypesForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskSourceTaskRequestMap = carouselTaskNormalTaskMapMap.get(taskRequest);
        return taskSourceTaskRequestMap.entrySet().stream()
                .flatMap(entry -> entry.getKey().getWorkTaskTypesForRequest(entry.getValue()).stream())
                .collect(Collectors.toSet());

    }

    @Override
    public void setWorkTaskTypeBandwidthsForRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap) {
        throw new IllegalArgumentException("IMPLEMENT THIS");
    }

    @Override
    public double offerFee(CycleWorkerGrouping cycleWorkerGrouping, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        CycleSubspanGroup cycleSubSpanGroup = cycleWorkerGrouping.getCycleSubspanGroup();
        if (taskBatchForwardsQueue==null) initTaskBatchForwardsQueue();
        List<Double> list = new ArrayList<>();


        int entryTokenSize = cycleSubSpanGroup.getSize();

        // Entry token is set to live when in use by an auction.
        EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryEntryToken = getEntryTokenManager().findLiveEntryToken();

        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequestFromToken = getEntryTokenManager().getTaskRequestFromToken(cycleFactoryEntryToken);

        if (entryTokenSize!=cycleFactoryEntryToken.size()) throw new IllegalArgumentException("Wrong entry token retrieved");

        Map<TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>, FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> cycleFactoryFlexibleEntryTokenMap = flexibleTaskRequestMap.get(taskRequestFromToken);

        boolean checkForFlexi = cycleFactoryFlexibleEntryTokenMap !=null && !cycleFactoryFlexibleEntryTokenMap.isEmpty();

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> cycleFactoryEntryTokenMap = carouselTaskNormalTaskMapMap.get(taskRequestFromToken);

        Set<WorkSchemaNodeTaskSource> cycleFactories = cycleFactoryEntryTokenMap.keySet();

        Map<Integer, Set<CycleSubspanGroup>> cacheOfSmallerCycleSubspanGroups = new HashMap<>();

        for (TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> taskSource : cycleFactories) {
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
                double bestFee = Double.POSITIVE_INFINITY;
                CycleSubspanGroup optimalGroup = null;
                for (CycleSubspanGroup cycleSubspanGroup : cycleSubspanGroups) {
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

    // TODO Pull this method up?
    @Override
    public void setAllocationCostFunctionGenerator(AllocationCostFunctionGenerator allocationCostFunctionGenerator) {
        taskSources.forEach(cycleFactory -> {
            if (cycleFactory instanceof AbstractSchemaNodeFactory concreteDescendant)
                concreteDescendant.setAllocationCostFunctionGenerator(allocationCostFunctionGenerator);
        });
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

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        super.receiveWorkerGrouping(workerGrouping, taskRequest);
        CycleWorkerGrouping cycleWorkerGrouping = workerGrouping.unboxWorkerGrouping(taskRequest);

        TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch = taskBatchForwardsQueue.poll();
        taskBatchBackwardsQueue.push(taskBatch);

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> cycleFactoryEntryTokenMap = carouselTaskNormalTaskMapMap.get(taskRequest);

        Set<WorkSchemaNodeTaskSource> cycleFactories = cycleFactoryEntryTokenMap.keySet();

        Map<TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>, FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> flexibleEntryTokens = flexibleTaskRequestMap.get(taskRequest);

        boolean checkForFlexi = flexibleEntryTokens != null;

        for (TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> workProjectSeriesFactory : cycleFactories) {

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
    public TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> getLargestUnallocatedTask() {
         // I think this inline search is superseded by the EntryTokenManager init stage.
//        int maxUnallocatedTokenSize = this.getMaxUnallocatedTokenSize();
//        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> task = super.getTaskOfSize(maxUnallocatedTokenSize);
        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> task = super.getLargestUnallocatedTask();

        recordMatchingTaskRequests(task);
        return task;
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch = taskBatchBackwardsQueue.poll();
        taskBatchForwardsQueue.push(taskBatch);

        Set<WorkSchemaNodeTaskSource> cycleFactories = carouselTaskNormalTaskMapMap.get(taskRequest).keySet();

        Map<TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>, FlexibleEntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> flexibleEntryTokens = flexibleTaskRequestMap.get(taskRequest);

        boolean checkForFlexi = flexibleEntryTokens != null;

        for (TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> workProjectSeriesFactory : cycleFactories) {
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
    public TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> getTaskOfSize(int size) {
        if (!this.hasTokensOfSize(size))
            throw new IllegalArgumentException("No tokens of this size: " + size);
        TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskOfSize = super.getTaskOfSize(size);
        recordMatchingTaskRequests(taskOfSize);
        return taskOfSize;
    }

    @Override
    public void setBoxToConstrainCycle(NoOverlapDomainBox boxToConstrainCycle) {
        super.setBoxToConstrainCycle(boxToConstrainCycle);
        for (TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> factory : taskSources) {
            if (factory instanceof DomainConstrainedTaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> domainFactory) {
                domainFactory.setBoxToConstrainCycle(null); // Trying the algorithm with the Carousel taking full responsibility for the constraining box checks.
                domainFactory.setResourceMonitor(this);
            }
        }
    }

    private TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> retrieveTaskRequest(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> carouselTaskRequest, TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> workProjectSeriesFactory) {
        return carouselTaskNormalTaskMapMap.get(carouselTaskRequest).get(workProjectSeriesFactory);
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return taskSources.stream().anyMatch(cycleFactory -> cycleFactory.hasTokensOfSize(tokenSize));
    }

    @Override
    public int getMaxUnallocatedTokenSize() {
        // I think this is now superseded by the entry token manager init stage.
        return super.getMaxUnallocatedTokenSize();
//        boolean seen = false;
//        Integer best = null;
//        for (WorkProjectSeriesFactory workProjectSeriesFactory : cycleFactories) {
//            Integer maxUnallocatedTokenSize = workProjectSeriesFactory.getMaxUnallocatedTokenSize();
//            if (!seen || maxUnallocatedTokenSize.compareTo(best) > 0) {
//                seen = true;
//                best = maxUnallocatedTokenSize;
//            }
//        }
//        return seen ? best : 0;
    }

    private void recordMatchingTaskRequests(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        int sizeOfThisToken = taskRequest.getEntryTokenSize();
        if (getBoxConstrainingCycle()==null) throw new IllegalStateException("Cannot process this method without a box - need to know nesting.");

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> fullSizeTaskRequestMap = taskSources.stream().filter(
                        cycleFactory -> cycleFactory.hasTokensOfSize(sizeOfThisToken)
                )
                .collect(Collectors.toMap(
                        cycleFactory -> cycleFactory,
                        cycleFactory -> cycleFactory.getTaskOfSize(sizeOfThisToken)
                ));

        Map<WorkSchemaNodeTaskSource, TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> completeTaskRequestMap = new HashMap<>(fullSizeTaskRequestMap);

        if (sizeOfThisToken > 1) {
            Set<WorkSchemaNodeTaskSource> workProjectSeriesFactoryHashSet = new HashSet<>(taskSources);
            workProjectSeriesFactoryHashSet.removeAll(fullSizeTaskRequestMap.keySet());
            if (!workProjectSeriesFactoryHashSet.isEmpty()) {
                ArrayDeque<WorkSchemaNodeTaskSource> workProjectSeriesFactoryArrayDeque = new ArrayDeque<>(workProjectSeriesFactoryHashSet);
                while (!workProjectSeriesFactoryArrayDeque.isEmpty()) {
                    WorkSchemaNodeTaskSource poll = workProjectSeriesFactoryArrayDeque.poll();
                    TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> largestUnallocatedTask = poll.getLargestUnallocatedTask();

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

    @Override
    public List<EntryToken<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedTokenList() {
        return this.entryTokenManager.peekUnusedTokenQueue();
    }

    private void initTaskBatchForwardsQueue() {
        taskBatchForwardsQueue= new ArrayDeque<>(taskBatchTreeSet);
    }

    @Override
    public CarouselSchemaNodeFactory unboxSource() {
        return this;
    }

    @Override
    public int getTotalTaskBandwidth() {
        return taskSources.stream().mapToInt(TaskSource::getTotalTaskBandwidth).sum();
    }

    @Override
    public int getMaxTaskBandwidth() {
        return taskSources.stream().mapToInt(TaskSource::getMaxTaskBandwidth).max().orElse(0);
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
}
