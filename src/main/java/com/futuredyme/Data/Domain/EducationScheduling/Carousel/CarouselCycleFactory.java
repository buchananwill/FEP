package com.futuredyme.Data.Domain.EducationScheduling.Carousel;

import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.CarouselScheduling.Carousel;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Time.CycleSubspanJoin;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CachedAllocationDataAggregator;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.ServiceProductCycleCache;
import com.futuredyme.Algorithms.Tessellation.ResourceMonitor;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Algorithms.Tessellation.Observer;
import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// TODO Handle the case where no students have selected a certain elective.
public class CarouselCycleFactory extends CycleFactory implements ResourceMonitor {

    private final Carousel carousel;
    private final Set<CycleFactory> cycleFactories;
    private final Map<TaskRequest<CycleFactory, CycleWorkerGrouping>, Map<CycleFactory, FlexibleEntryToken<CycleFactory, CycleWorkerGrouping>>> flexibleTaskRequestMap = new HashMap<>();
    private final Map<KnowledgeDomain, Set<CycleFactory>> serviceProductCategorySetMap = new HashMap<>();
    private final Map<KnowledgeDomain, WorkTaskTypeBandwidthToken> serviceProductCategoryBandwidthMap = new HashMap<>();
    private final Map<TaskRequest<CycleFactory, CycleWorkerGrouping>, Map<CycleFactory, TaskRequest<CycleFactory, CycleWorkerGrouping>>> carouselTaskNormalTaskMapMap = new HashMap<>();
    private final Set<Observer> observers = new HashSet<>();
    // Forwards and backwards queue to track the presumed order of consuming entry tokens. DANGER ASSUMPTION.
    private final TreeSet<TaskBatch<CycleFactory, CycleWorkerGrouping>> taskBatchTreeSet;
    private final Deque<TaskBatch<CycleFactory, CycleWorkerGrouping>> taskBatchBackwardsQueue = new ArrayDeque<>();
    private Deque<TaskBatch<CycleFactory, CycleWorkerGrouping>> taskBatchForwardsQueue = null;
    public CarouselCycleFactory(WorkProjectSeriesSchema carouselWorkProjectSeriesSchema, Carousel carousel, ServiceProductCycleCache cycleCache, TimetableQuery queryEngine, Schedule schedule) {
        super(carouselWorkProjectSeriesSchema, cycleCache, queryEngine, schedule);
        this.cycleFactories = extractSchemasOnCarousel(carousel)
                .filter(Objects::nonNull)
                .map(serviceProductSeriesSchema -> new CycleFactory(serviceProductSeriesSchema, cycleCache, queryEngine, schedule))
                .collect(Collectors.toSet());
        taskBatchTreeSet = new TreeSet<>(TaskBatch.getComparator());
        this.carousel = carousel;

        mapServiceProductCategoriesToFactorySets();
        updateFactoryBandwidthFromSubscribersPerKnowledgeDomain();
    }

    private Stream<WorkProjectSeriesSchema> extractSchemasOnCarousel(Carousel carousel) {
        return carousel.getCarouselCourses().stream()
                        .filter(serviceProductSeriesSchema -> carousel.getSubscribers().stream()
                                .anyMatch(carouselOrderItem -> carouselOrderItem.isActive() && carouselOrderItem
                                        .getWorkProjectSeriesSchema().equals(serviceProductSeriesSchema)));

    }

    private void mapServiceProductCategoriesToFactorySets() {
        for (CycleFactory cycleFactory : cycleFactories) {
            KnowledgeDomain knowledgeDomain = cycleFactory.getCourse().getWorkTaskType().getKnowledgeDomain();
            serviceProductCategorySetMap.computeIfAbsent(knowledgeDomain, k -> new HashSet<>()).add(cycleFactory);
        }
    }

    private void updateFactoryBandwidthFromSubscribersPerKnowledgeDomain() {
        for (CycleFactory cycleFactory : cycleFactories) {
            KnowledgeDomain knowledgeDomain = cycleFactory.getCourse().getWorkTaskType().getKnowledgeDomain();
            WorkTaskTypeBandwidthToken bandwidthPerServiceProductCategory = this.serviceProductCategoryBandwidthMap.computeIfAbsent(
                    knowledgeDomain,
                    k-> carousel.getBandwidthPerKnowledgeDomain(knowledgeDomain)
            );
            cycleFactory.setProviderBandwidth(bandwidthPerServiceProductCategory);
        }
    }

    public Carousel getCarousel() {
        return carousel;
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
    public void update() {
        super.update();
        notifyFullStack();
    }

    @Override
    public TaskRequest<CycleFactory, CycleWorkerGrouping> getLargestUnallocatedTask() {
        int maxUnallocatedTokenSize = this.getMaxUnallocatedTokenSize();
        TaskRequest<CycleFactory, CycleWorkerGrouping> task = super.getTaskOfSize(maxUnallocatedTokenSize);

        recordMatchingTaskRequests(task);
        return task;
    }

    private void recordMatchingTaskRequests(TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequest) {
        int sizeOfThisToken = taskRequest.getEntryTokenSize();
        if (getBoxConstrainingCycle()==null) throw new IllegalStateException("Cannot process this method without a box - need to know nesting.");

        Map<CycleFactory, TaskRequest<CycleFactory, CycleWorkerGrouping>> fullSizeTaskRequestMap = cycleFactories.stream().filter(
                        cycleFactory -> cycleFactory.hasTokensOfSize(sizeOfThisToken)
                )
                .collect(Collectors.toMap(
                        cycleFactory -> cycleFactory,
                        cycleFactory -> cycleFactory.getTaskOfSize(sizeOfThisToken)
                ));

        HashMap<CycleFactory, TaskRequest<CycleFactory, CycleWorkerGrouping>> completeTaskRequestMap = new HashMap<>(fullSizeTaskRequestMap);

        if (sizeOfThisToken > 1) {
            HashSet<CycleFactory> cycleFactoryHashSet = new HashSet<>(cycleFactories);
            cycleFactoryHashSet.removeAll(fullSizeTaskRequestMap.keySet());
            if (!cycleFactoryHashSet.isEmpty()) {
                ArrayDeque<CycleFactory> cycleFactoryArrayDeque = new ArrayDeque<>(cycleFactoryHashSet);
                while (!cycleFactoryArrayDeque.isEmpty()) {
                    CycleFactory poll = cycleFactoryArrayDeque.poll();
                    TaskRequest<CycleFactory, CycleWorkerGrouping> largestUnallocatedTask = poll.getLargestUnallocatedTask();

                    FlexibleEntryToken<CycleFactory, CycleWorkerGrouping> cycleFactoryFlexibleEntryToken = new FlexibleEntryToken<>(sizeOfThisToken, largestUnallocatedTask);
                    TaskRequest<CycleFactory, CycleWorkerGrouping> cycleFactoryTaskRequest = new TaskRequest<>(poll, cycleFactoryFlexibleEntryToken);
                    flexibleTaskRequestMap.computeIfAbsent(taskRequest, k -> new HashMap<>()).put(poll, cycleFactoryFlexibleEntryToken);

                    completeTaskRequestMap.put(poll, cycleFactoryTaskRequest);
                }
            }
        }



        TaskBatch<CycleFactory, CycleWorkerGrouping> cycleFactoryTaskBatch = new TaskBatch<>(completeTaskRequestMap.values(), getBoxConstrainingCycle().getDegreeOfNesting(), sizeOfThisToken);
        taskBatchTreeSet.add(cycleFactoryTaskBatch);


        Map<CycleFactory, TaskRequest<CycleFactory, CycleWorkerGrouping>> entryTokenCycleFactoryMap = completeTaskRequestMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue
        ));
        carouselTaskNormalTaskMapMap.put(taskRequest, entryTokenCycleFactoryMap);

    }

    @Override
    public TaskRequest<CycleFactory, CycleWorkerGrouping> getTaskOfSize(int size) {
        if (!this.hasTokensOfSize(size))
            throw new IllegalArgumentException("No tokens of this size: " + size);
        TaskRequest<CycleFactory, CycleWorkerGrouping> taskOfSize = super.getTaskOfSize(size);
        recordMatchingTaskRequests(taskOfSize);
        return taskOfSize;
    }

    @Override
    public void receiveWorkerGrouping(@NotNull WorkerGrouping<CycleFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequest) {
        super.receiveWorkerGrouping(workerGrouping, taskRequest);
        CycleWorkerGrouping cycleWorkerGrouping = workerGrouping.unboxWorkerGrouping(taskRequest);

        TaskBatch<CycleFactory, CycleWorkerGrouping> taskBatch = taskBatchForwardsQueue.poll();
        taskBatchBackwardsQueue.push(taskBatch);

        Map<CycleFactory, TaskRequest<CycleFactory, CycleWorkerGrouping>> cycleFactoryEntryTokenMap = carouselTaskNormalTaskMapMap.get(taskRequest);

        Set<CycleFactory> cycleFactories = cycleFactoryEntryTokenMap.keySet();

        Map<CycleFactory, FlexibleEntryToken<CycleFactory, CycleWorkerGrouping>> flexibleEntryTokens = flexibleTaskRequestMap.get(taskRequest);

        boolean checkForFlexi = flexibleEntryTokens != null;

        for (CycleFactory cycleFactory : cycleFactories) {

            Optional<FlexibleEntryToken<CycleFactory, CycleWorkerGrouping>> optionalCycleFactoryFlexibleEntryToken = Optional.empty();
            if (checkForFlexi) {
                optionalCycleFactoryFlexibleEntryToken = Optional.ofNullable(flexibleEntryTokens.get(cycleFactory));
            }
            if (optionalCycleFactoryFlexibleEntryToken.isPresent()) {
                    CycleSubspanGroup optimalGroup = optionalCycleFactoryFlexibleEntryToken.get().getOptimalGroup(cycleWorkerGrouping.getCycleSubspanGroup());
                    cycleFactory.receiveWorkerGrouping(new CycleWorkerGrouping(optimalGroup), optionalCycleFactoryFlexibleEntryToken.get().getTaskRequest());
            } else {
                cycleFactory.receiveWorkerGrouping(workerGrouping, taskRequest);
            }
        }
    }

    @Override
    public void recallWorkerGrouping(@NotNull WorkerGrouping<CycleFactory, CycleWorkerGrouping> workerGrouping, @NotNull TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequest) {
        TaskBatch<CycleFactory, CycleWorkerGrouping> taskBatch = taskBatchBackwardsQueue.poll();
        taskBatchForwardsQueue.push(taskBatch);

        Set<CycleFactory> cycleFactories = carouselTaskNormalTaskMapMap.get(taskRequest).keySet();

        Map<CycleFactory, FlexibleEntryToken<CycleFactory, CycleWorkerGrouping>> flexibleEntryTokens = flexibleTaskRequestMap.get(taskRequest);

        boolean checkForFlexi = flexibleEntryTokens != null;

        for (CycleFactory cycleFactory : cycleFactories) {
            TaskRequest<CycleFactory, CycleWorkerGrouping> cycleFactoryEntryToken = retrieveTaskRequest(taskRequest, cycleFactory);
            Optional<FlexibleEntryToken<CycleFactory, CycleWorkerGrouping>> optionalCycleFactoryFlexibleEntryToken = Optional.empty();
            if (checkForFlexi) {
                optionalCycleFactoryFlexibleEntryToken = Optional.ofNullable(flexibleEntryTokens.get(cycleFactory));
            }
            if (optionalCycleFactoryFlexibleEntryToken.isPresent()) {
                CycleWorkerGrouping cycleWorkerGrouping = workerGrouping.unboxWorkerGrouping(taskRequest);
                CycleSubspanGroup optimalGroup = optionalCycleFactoryFlexibleEntryToken.get().getOptimalGroup(cycleWorkerGrouping.getCycleSubspanGroup());
                    cycleFactory.recallWorkerGrouping(new CycleWorkerGrouping(optimalGroup), optionalCycleFactoryFlexibleEntryToken.get().getTaskRequest());

            } else {
                cycleFactory.recallWorkerGrouping(workerGrouping, cycleFactoryEntryToken);
            }
        }
        super.recallWorkerGrouping(workerGrouping, taskRequest);
    }

    private TaskRequest<CycleFactory, CycleWorkerGrouping> retrieveTaskRequest(TaskRequest<CycleFactory, CycleWorkerGrouping> carouselTaskRequest, CycleFactory cycleFactory) {
        return carouselTaskNormalTaskMapMap.get(carouselTaskRequest).get(cycleFactory);
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return cycleFactories.stream().anyMatch(cycleFactory -> cycleFactory.hasTokensOfSize(tokenSize));
    }

    @Override
    public int getTotalTaskBandwidth() {
        return serviceProductCategoryBandwidthMap.values().stream().mapToInt(WorkTaskTypeBandwidthToken::getValue).sum();
    }

    @Override
    public int getMaxTaskBandwidth() {
        return cycleFactories.stream().mapToInt(CycleFactory::getMaxTaskBandwidth).max().orElse(0);
    }

    @Override
    public int getMaxUnallocatedTokenSize() {
        boolean seen = false;
        Integer best = null;
        for (CycleFactory cycleFactory : cycleFactories) {
            Integer maxUnallocatedTokenSize = cycleFactory.getMaxUnallocatedTokenSize();
            if (!seen || maxUnallocatedTokenSize.compareTo(best) > 0) {
                seen = true;
                best = maxUnallocatedTokenSize;
            }
        }
        return seen ? best : 0;
    }

    @Override
    public int countTokensOfSize(int tokenSize) {
        return cycleFactories.stream()
                .map(cycleFactory -> cycleFactory.countTokensOfSize(tokenSize))
                .max(Comparator.naturalOrder())
                .orElse(0);
    }

    @Override
    public List<CycleFactory> getNodeLinks() {
        List<CycleFactory> cycleFactoriesList = new ArrayList<>(this.cycleFactories);
        cycleFactoriesList.add(this);
        return cycleFactoriesList;
    }

    @Override
    public WorkProjectSeries build() {
        if (!this.workProjectSeries.getCompletedStatus()) {
            buildCarouselCycles();
        }

        this.workProjectSeries.setCompletedStatus(true);

        return this.workProjectSeries;
    }

    public List<WorkProjectSeries> buildCarouselCycles() {
        return cycleFactories.stream().map(CycleFactory::build).toList();
    }

    @Override
    public String toString() {
        return "CarouselFactory{" +
                workProjectSeries.getId() +
                "; " + this.workProjectSeries.getServiceProductCycleSchema().getKnowledgeLevel().toString() +
                "}";
    }

    @Override
    public void setBoxToConstrainCycle(AbstractCycleBox boxToConstrainCycle) {
        super.setBoxToConstrainCycle(boxToConstrainCycle);
        for (CycleFactory factory : cycleFactories) {
            factory.setBoxToConstrainCycle(null); // Trying the algorithm with the Carousel taking full responsibility for the constraining box checks.
            factory.setResourceMonitor(this);
        }
    }

    @Override
    public double offerFee(CycleSubspanGroup cycleSubSpanGroup) {
        if (taskBatchForwardsQueue==null) initTaskBatchForwardsQueue();
        List<Double> list = new ArrayList<>();


        int entryTokenSize = cycleSubSpanGroup.getSize();

        // Entry token is set to live when in use by an auction.
        EntryToken<CycleFactory, CycleWorkerGrouping> cycleFactoryEntryToken = tokenManager.findLiveEntryToken();

        TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequestFromToken = tokenManager.getTaskRequestFromToken(cycleFactoryEntryToken);

        if (entryTokenSize!=cycleFactoryEntryToken.size()) throw new IllegalArgumentException("Wrong entry token retrieved");

        Map<CycleFactory, FlexibleEntryToken<CycleFactory, CycleWorkerGrouping>> cycleFactoryFlexibleEntryTokenMap = flexibleTaskRequestMap.get(taskRequestFromToken);

        boolean checkForFlexi = cycleFactoryFlexibleEntryTokenMap !=null && !cycleFactoryFlexibleEntryTokenMap.isEmpty();

        Map<CycleFactory, TaskRequest<CycleFactory, CycleWorkerGrouping>> cycleFactoryEntryTokenMap = carouselTaskNormalTaskMapMap.get(taskRequestFromToken);

        Set<CycleFactory> cycleFactories = cycleFactoryEntryTokenMap.keySet();

        Map<Integer, Set<CycleSubspanGroup>> cacheOfSmallerCycleSubspanGroups = new HashMap<>();

        for (CycleFactory cycleFactory : cycleFactories) {
            Optional<FlexibleEntryToken<CycleFactory, CycleWorkerGrouping>> flexibleEntryTokenOptional = Optional.empty();
            if (checkForFlexi) {
                flexibleEntryTokenOptional =  Optional.ofNullable(cycleFactoryFlexibleEntryTokenMap.get(cycleFactory));
            }
            if (flexibleEntryTokenOptional.isPresent()){
                FlexibleEntryToken<CycleFactory, CycleWorkerGrouping> cycleFactoryFlexibleEntryToken = flexibleEntryTokenOptional.get();
                Set<CycleSubspan> cycleSubSpans = cycleSubSpanGroup.getCycleSubSpans();
                Integer size = cycleFactoryFlexibleEntryToken.getEntryToken().size();
                if (!cacheOfSmallerCycleSubspanGroups.containsKey(size)) {
                Set<CycleSubspanGroup> smallerGroups = cycleSubSpans.stream()
                        .map(CycleSubspan::getCycleSubspanJoins)
                        .flatMap(Set::stream)
                        .map(CycleSubspanJoin::getCycleSubspanGroup)
                        .filter(cycleSubspanGroup -> cycleSubspanGroup.getSize().equals(size))
                        .filter(cycleSubspanGroup -> cycleSubSpans.containsAll(cycleSubspanGroup.getCycleSubSpans()))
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
                    double offeredFee = cycleFactory.offerFee(cycleSubSpanGroup);
                    if (offeredFee <= bestFee) {
                        bestFee = offeredFee;
                        optimalGroup = cycleSubspanGroup;
                    }
                }
                cycleFactoryFlexibleEntryToken.addOptimalMapping(cycleSubSpanGroup, optimalGroup);
                list.add(bestFee);
            } else {
            Double offerFee = cycleFactory.offerFee(cycleSubSpanGroup);
                list.add(offerFee);
            }
        }
        if (list.stream().anyMatch(aDouble -> aDouble.isInfinite())) {
            return Double.POSITIVE_INFINITY;
        }
        return list.stream().reduce(Double::sum).map(aDouble -> aDouble / list.size()).orElse(0D);
    }

    @Override
    public void setAllocationCostCalculator(CachedAllocationDataAggregator allocationCalculator) {
        super.setAllocationCostCalculator(allocationCalculator);
        cycleFactories.forEach(cycleFactory -> cycleFactory.setAllocationCostCalculator(allocationCalculator));
    }

    @Override
    public Set<WorkProjectSeriesNodeLink> establishQueueTreeNodeLink(CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        Set<WorkProjectSeriesNodeLink> serviceProductSeriesNodeLinks = super.establishQueueTreeNodeLink(cycleSubspanGroup, queueTreeNode);
        cycleFactories.stream().map(cycleFactory -> cycleFactory.establishQueueTreeNodeLink(cycleSubspanGroup, queueTreeNode)).forEach(serviceProductSeriesNodeLinks::addAll);
        return serviceProductSeriesNodeLinks;
    }

    @Override
    public CarouselCycleFactory unboxSource() {
        return this;
    }

    private void initTaskBatchForwardsQueue() {
        taskBatchForwardsQueue= new ArrayDeque<>(taskBatchTreeSet);
    }

    public Set<CycleFactory> getFactories() {
        return Set.copyOf(cycleFactories);
    }
}
