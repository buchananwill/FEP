package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleAllocationCalculator;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.School.ResourceMonitor;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.HungarianAuction.Elements.EntryToken;
import com.futuredyme.Data.HungarianAuction.Elements.TaskBatch;
import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Tessellation.Observer;
import org.apache.logging.log4j.util.PropertySource;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

// TODO Handle the case where no students have selected a certain elective.
public class CarouselCycleFactory extends CycleFactory implements ResourceMonitor {

    private Carousel carousel;
    private final Set<CycleFactory> cycleFactories;
    private final Map<ServiceProductType, CycleFactory> serviceProductTypeCycleFactoryMap = new HashMap<>();
    private final Map<ServiceProductCategory, Set<CycleFactory>> serviceProductCategorySetMap = new HashMap<>();
    private final Map<EntryToken<CycleFactory>, Map<CycleFactory, EntryToken<CycleFactory>>> carouselTokenFactoryTokenMapMap = new HashMap<>();
    private final Set<Observer> observers = new HashSet<>();
    private final Set<ServiceProductCycle> finishedCycles = new HashSet<>();
    // Forwards and backwards queue to track the presumed order of consuming entry tokens. DANGER ASSUMPTION.
    private final TreeSet<TaskBatch<CycleFactory>> taskBatchTreeSet;
    private final Deque<TaskBatch<CycleFactory>> taskBatchBackwardsQueue = new ArrayDeque<>();
    private final Map<TaskBatch<CycleFactory>, EntryToken<CycleFactory>> batchToTokenMap = new HashMap<>();
    private Deque<TaskBatch<CycleFactory>> taskBatchForwardsQueue = null;
    public CarouselCycleFactory(ServiceProductCycleSchema carouselServiceProductCycleSchema, Carousel carousel, ServiceProductCycleCache cycleCache, TimetableQuery queryEngine) {
        super(carouselServiceProductCycleSchema, cycleCache, queryEngine);
        this.cycleFactories = extractSchemasOnCarousel(carousel)
                .map(serviceProductCycleSchema -> new CycleFactory(serviceProductCycleSchema, cycleCache, queryEngine))
                .collect(Collectors.toSet());
        taskBatchTreeSet = new TreeSet<>(TaskBatch.getComparator());
        this.carousel = carousel;
        mapServiceProductsToFactories();
        mapServiceProductCategoriesToFactorySets();
        updateFactoryBandwidthFromSubscribersPerCategory();
    }

    private void updateFactoryBandwidthFromSubscribersPerCategory() {
        Map<ServiceProductCategory, Integer> bandwidthCache = new HashMap<>();

        for (CycleFactory cycleFactory : cycleFactories) {
            ServiceProductCategory productCategory = cycleFactory.getCourse().getServiceProductType().getProductCategory();
            int bandwidthPerServiceProductCategory = bandwidthCache.computeIfAbsent(
                    productCategory,
                    k-> carousel.getBandwidthPerServiceProductCategory(productCategory)
            );
            cycleFactory.setProviderBandwidth(bandwidthPerServiceProductCategory);
        }
    }

    private void mapServiceProductCategoriesToFactorySets() {
        for (CycleFactory cycleFactory : cycleFactories) {
            ServiceProductCategory productCategory = cycleFactory.getCourse().getServiceProductType().getProductCategory();
            serviceProductCategorySetMap.computeIfAbsent(productCategory, k -> new HashSet<>()).add(cycleFactory);
        }
    }

    private void mapServiceProductsToFactories() {
        this.cycleFactories.forEach(cycleFactory -> serviceProductTypeCycleFactoryMap.put(cycleFactory.getCourse().getServiceProductType(), cycleFactory));
    }

    public CarouselCycleFactory(ServiceProductCycleSchema carouselServiceProductCycleSchema, Set<CycleFactory> cycleFactories, ServiceProductCycleCache cycleCache, TimetableQuery queryEngine) {
        super(carouselServiceProductCycleSchema, cycleCache, queryEngine);
        this.cycleFactories = cycleFactories;
        taskBatchTreeSet = new TreeSet<>(TaskBatch.getComparator());
    }

    private Stream<ServiceProductCycleSchema> extractSchemasOnCarousel(Carousel carousel) {
        return carousel.getCarouselCourses().stream()
                        .filter(serviceProductCycleSchema -> carousel.getSubscribers().stream()
                                .anyMatch(serviceProductCycleOrderItem -> serviceProductCycleOrderItem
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
    public TaskRequest<CycleFactory> getLargestUnallocatedTask() {
        int maxUnallocatedTokenSize = this.getMaxUnallocatedTokenSize();
        TaskRequest<CycleFactory> task = super.getTaskOfSize(maxUnallocatedTokenSize);
        EntryToken<CycleFactory> entryToken = task.getEntryToken();
        recordMatchingCycleFactoryTokens(entryToken);
        return task;
    }

    private void recordMatchingCycleFactoryTokens(EntryToken<CycleFactory> entryToken) {
        int sizeOfThisToken = entryToken.size();
        int tokensHeldOfThisSize = this.countTokensOfSize(sizeOfThisToken);
        if (this.boxToConstrainCycle==null) throw new IllegalStateException("Cannot process this method without a box - need to know nesting.");

        Map<CycleFactory, TaskRequest<CycleFactory>> taskRequestMap = cycleFactories.stream().filter(
                        cycleFactory -> cycleFactory.hasTokensOfSize(sizeOfThisToken)
                )
                .filter(cycleFactory -> cycleFactory.countTokensOfSize(sizeOfThisToken) == tokensHeldOfThisSize)
                .collect(Collectors.toMap(
                        cycleFactory -> cycleFactory,
                        cycleFactory -> cycleFactory.getTaskOfSize(sizeOfThisToken)
                ));

        TaskBatch<CycleFactory> cycleFactoryTaskBatch = new TaskBatch<>(taskRequestMap.values(), this.boxToConstrainCycle.getDegreeOfNesting(), sizeOfThisToken);
        taskBatchTreeSet.add(cycleFactoryTaskBatch);
        batchToTokenMap.put(cycleFactoryTaskBatch, entryToken);

        Map<CycleFactory, EntryToken<CycleFactory>> entryTokenCycleFactoryMap = taskRequestMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().getEntryToken()
        ));
        carouselTokenFactoryTokenMapMap.put(entryToken, entryTokenCycleFactoryMap);

    }

    @Override
    public TaskRequest<CycleFactory> getTaskOfSize(int size) {
        if (!this.hasTokensOfSize(size))
            throw new IllegalArgumentException("No tokens of this size: " + size);
        TaskRequest<CycleFactory> taskOfSize = super.getTaskOfSize(size);
        EntryToken<CycleFactory> entryToken = taskOfSize.getEntryToken();
        recordMatchingCycleFactoryTokens(entryToken);
        return taskOfSize;
    }

    @Override
    public void receiveWorkerGrouping(WorkerGrouping<CycleFactory> workerGrouping, EntryToken<CycleFactory> carouselEntryToken) {
        super.receiveWorkerGrouping(workerGrouping, carouselEntryToken);

        TaskBatch<CycleFactory> taskBatch = taskBatchForwardsQueue.poll();
        taskBatchBackwardsQueue.push(taskBatch);

        Set<CycleFactory> cycleFactories = carouselTokenFactoryTokenMapMap.get(carouselEntryToken).keySet();

        cycleFactories.forEach(cycleFactory -> {
                    EntryToken<CycleFactory> cycleFactoryEntryToken = retrieveEntryToken(carouselEntryToken, cycleFactory);
                    cycleFactory.receiveWorkerGrouping(workerGrouping, cycleFactoryEntryToken);
                }
        );
    }

    private EntryToken<CycleFactory> retrieveEntryToken(EntryToken<CycleFactory> carouselEntryToken, CycleFactory cycleFactory) {
        return carouselTokenFactoryTokenMapMap.get(carouselEntryToken).get(cycleFactory);
    }

    @Override
    public void recallWorkerGrouping(WorkerGrouping<CycleFactory> workerGrouping, EntryToken<CycleFactory> entryToken) {
        TaskBatch<CycleFactory> taskBatch = taskBatchBackwardsQueue.poll();
        taskBatchForwardsQueue.push(taskBatch);

        Set<CycleFactory> cycleFactories = carouselTokenFactoryTokenMapMap.get(entryToken).keySet();

        cycleFactories.forEach(cycleFactory -> {
            EntryToken<CycleFactory> cycleFactoryEntryToken = retrieveEntryToken(entryToken, cycleFactory);
            cycleFactory.recallWorkerGrouping(workerGrouping, cycleFactoryEntryToken);
        });
        super.recallWorkerGrouping(workerGrouping, entryToken);
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return cycleFactories.stream().anyMatch(cycleFactory -> cycleFactory.hasTokensOfSize(tokenSize));
    }

    @Override
    public int getTotalTaskBandwidth() {
        return cycleFactories.stream().mapToInt(CycleFactory::getTotalTaskBandwidth).sum();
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
    public void rebateToken(EntryToken<CycleFactory> carouselEntryToken) {
        Set<CycleFactory> cycleFactories = carouselTokenFactoryTokenMapMap.get(carouselEntryToken).keySet();

        cycleFactories.forEach(cycleFactory -> {
            EntryToken<CycleFactory> cycleFactoryEntryToken = retrieveEntryToken(carouselEntryToken, cycleFactory);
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
                serviceProductCycle.getSessionId() +
                "; " + this.serviceProductCycle.getCourse().getServiceProductGroup().toString() +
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
    public double offerFee(CombinedCycleSubSpan combinedCycleSubSpan) {
        if (taskBatchForwardsQueue==null) initTaskBatchForwardsQueue();
        List<Double> list = new ArrayList<>();


        int entryTokenSize = combinedCycleSubSpan.getSize();

        // Entry token is set to live when in use by an auction.
        EntryToken<CycleFactory> cycleFactoryEntryToken = findLiveEntryToken();

        if (entryTokenSize!=cycleFactoryEntryToken.size()) throw new IllegalArgumentException("Wrong entry token retrieved");

        Set<CycleFactory> cycleFactories = carouselTokenFactoryTokenMapMap.get(cycleFactoryEntryToken).keySet();

        for (CycleFactory cycleFactory : cycleFactories) {
            Double offerFee = cycleFactory.offerFee(combinedCycleSubSpan);
            list.add(offerFee);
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

    private EntryToken<CycleFactory> findLiveEntryToken() {
        List<EntryToken<CycleFactory>> list = pendingAllocationTokens.stream().filter(EntryToken::isAuctionIsLive).toList();
        if (list.size() != 1)
            throw new IllegalStateException("Exactly one entry token must be active to call this method: " + list.size());
        else return list.get(0);
    }

    public Set<CycleFactory> getFactories() {
        return Set.copyOf(cycleFactories);
    }
}
