package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorkerGrouping;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanJoin;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleAllocationCalculator;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.School.ResourceMonitor;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.HungarianAuction.TaskElements.EntryToken;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Tessellation.Observer;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// TODO Handle the case where no students have selected a certain elective.
public class CarouselCycleFactory extends CycleFactory implements ResourceMonitor {

    public Carousel getCarousel() {
        return carousel;
    }

    private Carousel carousel;
    private final Set<CycleFactory> cycleFactories;
    private final Map<ServiceProductType, CycleFactory> serviceProductTypeCycleFactoryMap = new HashMap<>();

    private final Map<EntryToken<CycleFactory, CycleFactoryWorkerGrouping>, Map<CycleFactory, FlexibleEntryToken<CycleFactory, CycleFactoryWorkerGrouping>>> flexibleEntryTokenMap = new HashMap<>();

    private final Map<EntryToken<CycleFactory, CycleFactoryWorkerGrouping>, TaskRequest<CycleFactory, CycleFactoryWorkerGrouping>> originalTaskToFlexibleTaskMap = new HashMap<>();
    private final Map<KnowledgeDomain, Set<CycleFactory>> serviceProductCategorySetMap = new HashMap<>();
    private final Map<KnowledgeDomain, KnowledgeDomainBandwidthToken> serviceProductCategoryBandwidthMap = new HashMap<>();
    private final Map<EntryToken<CycleFactory, CycleFactoryWorkerGrouping>, Map<CycleFactory, EntryToken<CycleFactory, CycleFactoryWorkerGrouping>>> carouselTokenFactoryTokenMapMap = new HashMap<>();
    private final Set<Observer> observers = new HashSet<>();
    private final Set<ServiceProductCycle> finishedCycles = new HashSet<>();
    // Forwards and backwards queue to track the presumed order of consuming entry tokens. DANGER ASSUMPTION.
    private final TreeSet<TaskBatch<CycleFactory,CycleFactoryWorkerGrouping>> taskBatchTreeSet;
    private final Deque<TaskBatch<CycleFactory,CycleFactoryWorkerGrouping>> taskBatchBackwardsQueue = new ArrayDeque<>();
    private final Map<TaskBatch<CycleFactory,CycleFactoryWorkerGrouping>, EntryToken<CycleFactory, CycleFactoryWorkerGrouping>> batchToTokenMap = new HashMap<>();
    private Deque<TaskBatch<CycleFactory,CycleFactoryWorkerGrouping>> taskBatchForwardsQueue = null;
    public CarouselCycleFactory(ServiceProductCycleSchema carouselServiceProductCycleSchema, Carousel carousel, ServiceProductCycleCache cycleCache, TimetableQuery queryEngine) {
        super(carouselServiceProductCycleSchema, cycleCache, queryEngine);
        this.cycleFactories = extractSchemasOnCarousel(carousel)
                .filter(Objects::nonNull)
                .map(serviceProductCycleSchema -> new CycleFactory(serviceProductCycleSchema, cycleCache, queryEngine))
                .collect(Collectors.toSet());
        taskBatchTreeSet = new TreeSet<>(TaskBatch.getComparator());
        this.carousel = carousel;
        mapServiceProductsToFactories();
        mapServiceProductCategoriesToFactorySets();
        updateFactoryBandwidthFromSubscribersPerCategory();
    }

    private void updateFactoryBandwidthFromSubscribersPerCategory() {
        for (CycleFactory cycleFactory : cycleFactories) {
            KnowledgeDomain knowledgeDomain = cycleFactory.getCourse().getServiceProductType().getKnowledgeDomain();
            KnowledgeDomainBandwidthToken bandwidthPerServiceProductCategory = this.serviceProductCategoryBandwidthMap.computeIfAbsent(
                    knowledgeDomain,
                    k-> carousel.getBandwidthPerServiceProductCategory(knowledgeDomain)
            );
            cycleFactory.setProviderBandwidth(bandwidthPerServiceProductCategory);
        }
    }

    private void mapServiceProductCategoriesToFactorySets() {
        for (CycleFactory cycleFactory : cycleFactories) {
            KnowledgeDomain knowledgeDomain = cycleFactory.getCourse().getServiceProductType().getKnowledgeDomain();
            serviceProductCategorySetMap.computeIfAbsent(knowledgeDomain, k -> new HashSet<>()).add(cycleFactory);
        }
    }

    private void mapServiceProductsToFactories() {
        this.cycleFactories.forEach(cycleFactory -> serviceProductTypeCycleFactoryMap.put(cycleFactory.getCourse().getServiceProductType(), cycleFactory));
    }

    private Stream<ServiceProductCycleSchema> extractSchemasOnCarousel(Carousel carousel) {
        return carousel.getCarouselCourses().stream()
                        .filter(serviceProductCycleSchema -> carousel.getSubscribers().stream()
                                .anyMatch(serviceProductCycleOrderItem -> serviceProductCycleOrderItem.isActive() && serviceProductCycleOrderItem
                                        .getserviceProductCycleSchema().equals(serviceProductCycleSchema)));

    }

    public Set<ServiceProductCycle> getFinishedCycles() {
        return new HashSet<>(finishedCycles);
    }

    public CycleFactory getFactory(ServiceProductCycleSchema serviceProductCycleSchema) {
        return cycleFactories.stream().filter(cycleFactory -> cycleFactory.getCourse().equals(serviceProductCycleSchema)).findFirst().orElseThrow();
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
    public TaskRequest<CycleFactory, CycleFactoryWorkerGrouping> getLargestUnallocatedTask() {
        int maxUnallocatedTokenSize = this.getMaxUnallocatedTokenSize();
        TaskRequest<CycleFactory, CycleFactoryWorkerGrouping> task = super.getTaskOfSize(maxUnallocatedTokenSize);
        EntryToken<CycleFactory, CycleFactoryWorkerGrouping> entryToken = task.getEntryToken();
        recordMatchingCycleFactoryTokens(entryToken);
        return task;
    }

    private void recordMatchingCycleFactoryTokens(EntryToken<CycleFactory, CycleFactoryWorkerGrouping> entryToken) {
        int sizeOfThisToken = entryToken.size();
        if (this.boxToConstrainCycle==null) throw new IllegalStateException("Cannot process this method without a box - need to know nesting.");

        Map<CycleFactory, TaskRequest<CycleFactory, CycleFactoryWorkerGrouping>> fullSizeTaskRequestMap = cycleFactories.stream().filter(
                        cycleFactory -> cycleFactory.hasTokensOfSize(sizeOfThisToken)
                )
//                .filter(cycleFactory -> cycleFactory.countTokensOfSize(sizeOfThisToken) == tokensHeldOfThisSize)
                .collect(Collectors.toMap(
                        cycleFactory -> cycleFactory,
                        cycleFactory -> cycleFactory.getTaskOfSize(sizeOfThisToken)
                ));

        HashMap<CycleFactory, TaskRequest<CycleFactory, CycleFactoryWorkerGrouping>> completeTaskRequestMap = new HashMap<>(fullSizeTaskRequestMap);

        if (sizeOfThisToken > 1) {
            HashSet<CycleFactory> cycleFactoryHashSet = new HashSet<>(cycleFactories);
            cycleFactoryHashSet.removeAll(fullSizeTaskRequestMap.keySet());
            if (!cycleFactoryHashSet.isEmpty()) {
                ArrayDeque<CycleFactory> cycleFactoryArrayDeque = new ArrayDeque<>(cycleFactoryHashSet);
                while (!cycleFactoryArrayDeque.isEmpty()) {
                    CycleFactory poll = cycleFactoryArrayDeque.poll();
                    TaskRequest<CycleFactory, CycleFactoryWorkerGrouping> largestUnallocatedTask = poll.getLargestUnallocatedTask();
                    EntryToken<CycleFactory, CycleFactoryWorkerGrouping> undersizedEntryToken = largestUnallocatedTask.getEntryToken();
                    FlexibleEntryToken<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryFlexibleEntryToken = new FlexibleEntryToken<>(sizeOfThisToken, undersizedEntryToken);
                    flexibleEntryTokenMap.computeIfAbsent(entryToken, k -> new HashMap<>()).put(poll, cycleFactoryFlexibleEntryToken);
                    TaskRequest<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryTaskRequest = new TaskRequest<>(poll, cycleFactoryFlexibleEntryToken);
                    originalTaskToFlexibleTaskMap.put(undersizedEntryToken, cycleFactoryTaskRequest);
                    completeTaskRequestMap.put(poll, cycleFactoryTaskRequest);
                }
            }
        }



        TaskBatch<CycleFactory,CycleFactoryWorkerGrouping> cycleFactoryTaskBatch = new TaskBatch<>(completeTaskRequestMap.values(), this.boxToConstrainCycle.getDegreeOfNesting(), sizeOfThisToken);
        taskBatchTreeSet.add(cycleFactoryTaskBatch);
        batchToTokenMap.put(cycleFactoryTaskBatch, entryToken);

        Map<CycleFactory, EntryToken<CycleFactory, CycleFactoryWorkerGrouping>> entryTokenCycleFactoryMap = completeTaskRequestMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().getEntryToken()
        ));
        carouselTokenFactoryTokenMapMap.put(entryToken, entryTokenCycleFactoryMap);

    }

    @Override
    public TaskRequest<CycleFactory, CycleFactoryWorkerGrouping> getTaskOfSize(int size) {
        if (!this.hasTokensOfSize(size))
            throw new IllegalArgumentException("No tokens of this size: " + size);
        TaskRequest<CycleFactory, CycleFactoryWorkerGrouping> taskOfSize = super.getTaskOfSize(size);
        EntryToken<CycleFactory, CycleFactoryWorkerGrouping> entryToken = taskOfSize.getEntryToken();
        recordMatchingCycleFactoryTokens(entryToken);
        return taskOfSize;
    }

    @Override
    public void receiveWorkerGrouping(WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> workerGrouping, EntryToken<CycleFactory, CycleFactoryWorkerGrouping> carouselEntryToken) {
        super.receiveWorkerGrouping(workerGrouping, carouselEntryToken);

        TaskBatch<CycleFactory,CycleFactoryWorkerGrouping> taskBatch = taskBatchForwardsQueue.poll();
        taskBatchBackwardsQueue.push(taskBatch);

        Map<CycleFactory, EntryToken<CycleFactory, CycleFactoryWorkerGrouping>> cycleFactoryEntryTokenMap = carouselTokenFactoryTokenMapMap.get(carouselEntryToken);

        Set<CycleFactory> cycleFactories = cycleFactoryEntryTokenMap.keySet();

        Map<CycleFactory, FlexibleEntryToken<CycleFactory, CycleFactoryWorkerGrouping>> flexibleEntryTokens = flexibleEntryTokenMap.get(carouselEntryToken);

        boolean checkForFlexi = flexibleEntryTokens != null;

        for (CycleFactory cycleFactory : cycleFactories) {
            EntryToken<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryEntryToken = retrieveEntryToken(carouselEntryToken, cycleFactory);
            Optional<FlexibleEntryToken<CycleFactory, CycleFactoryWorkerGrouping>> optionalCycleFactoryFlexibleEntryToken = Optional.empty();
            if (checkForFlexi) {
                optionalCycleFactoryFlexibleEntryToken = Optional.ofNullable(flexibleEntryTokens.get(cycleFactory));
            }
            if (optionalCycleFactoryFlexibleEntryToken.isPresent()) {
                if (workerGrouping instanceof CycleFactoryWorkerGrouping cycleFactoryWorkerGrouping) {
                    CycleSubspanGroup optimalGroup = optionalCycleFactoryFlexibleEntryToken.get().getOptimalGroup(cycleFactoryWorkerGrouping.getCycleSubspanGroup());
                    cycleFactory.receiveWorkerGrouping(new CycleFactoryWorkerGrouping(optimalGroup), optionalCycleFactoryFlexibleEntryToken.get().getEntryToken());
                } else {
                    throw new IllegalStateException("Wrong work type.");
                }
            } else {
                cycleFactory.receiveWorkerGrouping(workerGrouping, cycleFactoryEntryToken);
            }
        }
    }

    private EntryToken<CycleFactory, CycleFactoryWorkerGrouping> retrieveEntryToken(EntryToken<CycleFactory, CycleFactoryWorkerGrouping> carouselEntryToken, CycleFactory cycleFactory) {
        return carouselTokenFactoryTokenMapMap.get(carouselEntryToken).get(cycleFactory);
    }

    @Override
    public void recallWorkerGrouping(WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> workerGrouping, EntryToken<CycleFactory, CycleFactoryWorkerGrouping> entryToken) {
        TaskBatch<CycleFactory,CycleFactoryWorkerGrouping> taskBatch = taskBatchBackwardsQueue.poll();
        taskBatchForwardsQueue.push(taskBatch);

        Set<CycleFactory> cycleFactories = carouselTokenFactoryTokenMapMap.get(entryToken).keySet();

        Map<CycleFactory, FlexibleEntryToken<CycleFactory, CycleFactoryWorkerGrouping>> flexibleEntryTokens = flexibleEntryTokenMap.get(entryToken);

        boolean checkForFlexi = flexibleEntryTokens != null;

        for (CycleFactory cycleFactory : cycleFactories) {
            EntryToken<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryEntryToken = retrieveEntryToken(entryToken, cycleFactory);
            Optional<FlexibleEntryToken<CycleFactory, CycleFactoryWorkerGrouping>> optionalCycleFactoryFlexibleEntryToken = Optional.empty();
            if (checkForFlexi) {
                optionalCycleFactoryFlexibleEntryToken = Optional.ofNullable(flexibleEntryTokens.get(cycleFactory));
            }
            if (optionalCycleFactoryFlexibleEntryToken.isPresent()) {
                if (workerGrouping instanceof CycleFactoryWorkerGrouping cycleFactoryWorkerGrouping) {
                    CycleSubspanGroup optimalGroup = optionalCycleFactoryFlexibleEntryToken.get().getOptimalGroup(cycleFactoryWorkerGrouping.getCycleSubspanGroup());
                    cycleFactory.recallWorkerGrouping(new CycleFactoryWorkerGrouping(optimalGroup), optionalCycleFactoryFlexibleEntryToken.get().getEntryToken());
                } else {
                    throw new IllegalStateException("Incorrect worker grouping received.");
                }
            } else {
                cycleFactory.recallWorkerGrouping(workerGrouping, cycleFactoryEntryToken);
            }
        }
        super.recallWorkerGrouping(workerGrouping, entryToken);
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return cycleFactories.stream().anyMatch(cycleFactory -> cycleFactory.hasTokensOfSize(tokenSize));
    }

    @Override
    public int getTotalTaskBandwidth() {
        return serviceProductCategoryBandwidthMap.values().stream().mapToInt(KnowledgeDomainBandwidthToken::getValue).sum();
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
    public void rebateToken(EntryToken<CycleFactory, CycleFactoryWorkerGrouping> carouselEntryToken) {
        Set<CycleFactory> cycleFactories = carouselTokenFactoryTokenMapMap.get(carouselEntryToken).keySet();

        cycleFactories.forEach(cycleFactory -> {
            EntryToken<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryEntryToken = retrieveEntryToken(carouselEntryToken, cycleFactory);
            cycleFactory.rebateToken(cycleFactoryEntryToken);
        });
        carouselTokenFactoryTokenMapMap.remove(carouselEntryToken);
        super.rebateToken(carouselEntryToken);
    }

    @Override
    public ServiceProductCycle build() {



        if (!this.serviceProductCycle.getCompletedStatus()) {
            finishedCycles.addAll(buildCarouselCycles());
        }

        // TODO better than overriding, would be to start with be right number of tokens dynamically, based on the factories on the carousel.
        this.serviceProductCycle.setCompletedStatus(true);

        return this.serviceProductCycle;
    }

    public List<ServiceProductCycle> buildCarouselCycles() {
        return cycleFactories.stream().map(CycleFactory::build).toList();
    }

    @Override
    public String toString() {
        return "CarouselFactory{" +
                serviceProductCycle.getId() +
                "; " + this.serviceProductCycle.getServiceProductCycleSchema().getKnowledgeLevel().toString() +
                "}";
    }

    @Override
    public CycleFactory setBoxToConstrainCycle(AbstractCycleBox boxToConstrainCycle) {
        super.setBoxToConstrainCycle(boxToConstrainCycle);
        for (CycleFactory factory : cycleFactories) {
            factory.setBoxToConstrainCycle(boxToConstrainCycle);
            factory.setResourceMonitor(this);
        }
        return this;
    }

    @Override
    public double offerFee(CycleSubspanGroup cycleSubSpanGroup) {
        if (taskBatchForwardsQueue==null) initTaskBatchForwardsQueue();
        List<Double> list = new ArrayList<>();


        int entryTokenSize = cycleSubSpanGroup.getSize();

        // Entry token is set to live when in use by an auction.
        EntryToken<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryEntryToken = findLiveEntryToken();

        if (entryTokenSize!=cycleFactoryEntryToken.size()) throw new IllegalArgumentException("Wrong entry token retrieved");

        Map<CycleFactory, FlexibleEntryToken<CycleFactory, CycleFactoryWorkerGrouping>> cycleFactoryFlexibleEntryTokenMap = flexibleEntryTokenMap.get(cycleFactoryEntryToken);

        boolean checkForFlexi = cycleFactoryFlexibleEntryTokenMap !=null && !cycleFactoryFlexibleEntryTokenMap.isEmpty();

        Map<CycleFactory, EntryToken<CycleFactory, CycleFactoryWorkerGrouping>> cycleFactoryEntryTokenMap = carouselTokenFactoryTokenMapMap.get(cycleFactoryEntryToken);

        Set<CycleFactory> cycleFactories = cycleFactoryEntryTokenMap.keySet();

        Map<Integer, Set<CycleSubspanGroup>> cacheOfSmallerCycleSubspanGroups = new HashMap<>();

        for (CycleFactory cycleFactory : cycleFactories) {
            Optional<FlexibleEntryToken<CycleFactory, CycleFactoryWorkerGrouping>> flexibleEntryTokenOptional = Optional.empty();
            if (checkForFlexi) {
                flexibleEntryTokenOptional =  Optional.ofNullable(cycleFactoryFlexibleEntryTokenMap.get(cycleFactory));
            }
            if (flexibleEntryTokenOptional.isPresent()){
                FlexibleEntryToken<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryFlexibleEntryToken = flexibleEntryTokenOptional.get();
                Set<CycleSubspan> cycleSubSpans = cycleSubSpanGroup.getCycleSubSpans();
                Integer size = cycleFactoryFlexibleEntryToken.getEntryToken().size();
                if (!cacheOfSmallerCycleSubspanGroups.containsKey(size)) {
                Set<CycleSubspanGroup> smallerGroups = cycleSubSpans.stream()
                        .map(CycleSubspan::getCycleSubspanJoins)
                        .flatMap(Set::stream)
                        .map(CycleSubspanJoin::getCycleSubspanGroup)
                        .filter(cycleSubspanGroup -> cycleSubspanGroup.getSize()==size)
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
                Double bestFee = Double.POSITIVE_INFINITY;
                CycleSubspanGroup optimalGroup = null;
                for (CycleSubspanGroup cycleSubspanGroup : cycleSubspanGroups) {
                    Double offeredFee = cycleFactory.offerFee(cycleSubSpanGroup);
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
    public void setAllocationCostCalculator(CycleAllocationCalculator allocationCalculator) {
        super.setAllocationCostCalculator(allocationCalculator);
        cycleFactories.forEach(cycleFactory -> cycleFactory.setAllocationCostCalculator(allocationCalculator));
    }

    private void initTaskBatchForwardsQueue() {
        taskBatchForwardsQueue= new ArrayDeque<>(taskBatchTreeSet);
    }

    private EntryToken<CycleFactory, CycleFactoryWorkerGrouping> findLiveEntryToken() {
        List<EntryToken<CycleFactory, CycleFactoryWorkerGrouping>> list = pendingAllocationTokens.stream().filter(EntryToken::isAuctionIsLive).toList();
        if (list.size() != 1)
            throw new IllegalStateException("Exactly one entry token must be active to call this method: " + list.size());
        else return list.get(0);
    }

    @Override
    public List<CycleFactory> getNodeLinks() {
        List<CycleFactory> cycleFactoriesList = new ArrayList<>(this.cycleFactories);
        cycleFactoriesList.add(this);
        return cycleFactoriesList;
    }

    public Set<CycleFactory> getFactories() {
        return Set.copyOf(cycleFactories);
    }

    @Override
    public List<ServiceProductCycleNodeLink> getServiceProductCycleNodeLinks(CycleSubspanGroup cycleSubspanGroup) {
        List<ServiceProductCycleNodeLink> serviceProductCycleNodeLinks = super.getServiceProductCycleNodeLinks(cycleSubspanGroup);
        cycleFactories.stream().map(cycleFactory -> cycleFactory.getServiceProductCycleNodeLinks(cycleSubspanGroup)).forEach(serviceProductCycleNodeLinks::addAll);
        return serviceProductCycleNodeLinks;
    }
}
