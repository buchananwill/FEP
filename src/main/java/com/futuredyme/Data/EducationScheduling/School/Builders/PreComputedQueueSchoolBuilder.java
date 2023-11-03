package com.futuredyme.Data.EducationScheduling.School.Builders;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.School.TaskQueueBuilder;
import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Data.HungarianAuction.Process.*;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PersonRegistryReadOnly;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME;

public class PreComputedQueueSchoolBuilder {
    private static final int ZERO_TOKEN_SIZE = 0;
    private static final int LONG_ALLOCATION_LIMIT = 8;
    private final ServiceProductCycleCache serviceProductCycleCache;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final PersonRegistryReadOnly personRegistry;
    private final AuctionHouse<CycleFactory> auctionHouse = new FixedQueueAuctionHouse<>();
    private final Deque<TaskBatch<CycleFactory>> forwardsQueue;
    private final Deque<TaskBatch<CycleFactory>> backwardsQueue = new ArrayDeque<>();
    private final Map<TaskBatch<CycleFactory>, MultiLayerCycleBox> batchToBoxMap;
    private final AtomicInteger totalAuctionCounter = new AtomicInteger();
    private boolean useDomainProxies = true;
    private Map<UserPartyRole, List<ServiceProductCycleSchema>> personToElectivesMap;


    public PreComputedQueueSchoolBuilder(CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly, CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly, ServiceProductCycleCache serviceProductCycleCache, PersonRegistryReadOnly personRegistry, TaskQueueBuilder taskQueueBuilder) {
        this.cycleBoxRegistryReadOnly = cycleBoxRegistryReadOnly;
        this.cycleFactoryRegistryReadOnly = cycleFactoryRegistryReadOnly;
        this.serviceProductCycleCache = serviceProductCycleCache;
        this.personRegistry = personRegistry;
        this.forwardsQueue = taskQueueBuilder.getTaskBatchForwardsDeque();
        this.batchToBoxMap = taskQueueBuilder.getBatchToBoxMap();

    }

    /**
     * RULES FOR ALLOCATION: <br/>
     * 1. It's faster to fail and backtrack than to try to forecast failure.<br/>
     * 2. Always include at least enough days to allocate a lesson time to every allocation entrant.<br/>
     * 3. Include days in tiers of the remaining availability of lesson times. Stop including tiers when days >= number of entrants.<br/>
     * 4. The default mode of allocation is to use proxies, limiting allocations to one per domain per auction.<br/>
     * 5. If auctions contain only a single entrant, or if the remaining periods are clustered on too few days, proxies are not used.
     */

    public AllocationAuction.AuctionState processTaskBatchQueue() {
        LocalTime start = LocalTime.now();
        boolean processForwards = true;
        int startingQueueSize = forwardsQueue.size();
        int currentRootNode = 0;
        int multiUndo = 5;
        while (!forwardsQueue.isEmpty()) {
            if (forwardsQueue.size() + backwardsQueue.size() != startingQueueSize)
                throw new IllegalStateException("Batch disappeared!");
            totalAuctionCounter.incrementAndGet();
            if (processForwards) {
                TaskBatch<CycleFactory> nextBatch = forwardsQueue.poll();
                processForwards = allocateNextBatch(nextBatch);
                if (processForwards) {
                    backwardsQueue.push(nextBatch);
                } else {
                    forwardsQueue.push(nextBatch);
                }
                batchToBoxMap.get(nextBatch).notifyFullStack();
            } else {
                if (backwardsQueue.isEmpty()) {
                    if (!useDomainProxies) {
                        return AllocationAuction.AuctionState.TREE_FAILURE;
                    } else {
                        useDomainProxies = false;
                        processForwards = true;
                        continue;
                    }
                }
                TaskBatch<CycleFactory> previousBatch = backwardsQueue.poll();
                AllocationAuction.AuctionState auctionState = auctionHouse.branchFromLastSuccessfulAuction();
                if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
                    backwardsQueue.push(previousBatch);
                    processForwards = true;
                    if (currentRootNode != backwardsQueue.size()) {
                        String progress = currentRootNode < backwardsQueue.size() ? "Forwards... :-) " : "Backwards... :-(";
                        currentRootNode = backwardsQueue.size();
                        System.out.println("Current root node of search: " + currentRootNode + " " + progress);
                    }
                } else {
                    forwardsQueue.push(previousBatch);
                }
                batchToBoxMap.get(previousBatch).notifyFullStack();
            }
            if (Duration.between(start, LocalTime.now()).toMillis() > 60_000) {
                System.out.println("Time out!");
                int undoTarget = multiUndo;
                multiUndo += 5;
                auctionHouse.undoSomeAuctions(undoTarget);
                int undoCounter = 0;
                while (!backwardsQueue.isEmpty() && undoCounter < undoTarget) {
                    TaskBatch<CycleFactory> poll = backwardsQueue.poll();
                    batchToBoxMap.get(poll).notifyFullStack();
                    forwardsQueue.push(poll);
                    undoCounter++;
                }
//                if (backwardsQueue.isEmpty())
//                    processForwards = true;
                start = LocalTime.now();
            }
        }


        return AllocationAuction.AuctionState.SUCCESS;
    }


    private boolean allocateNextBatch(TaskBatch<CycleFactory> nextBatch) {

        MultiLayerCycleBox personMultiLayerCycleBox = batchToBoxMap.get(nextBatch);

        // 2. Workers
        WorkerPool<CycleFactory> cycleFactoryWorkerPool = getCycleFactoryWorkerPool(personMultiLayerCycleBox);

        // Holding the auction.
        AllocationAuction.AuctionState auctionState = this.auctionHouse.taskBatchAuction(cycleFactoryWorkerPool, nextBatch, useDomainProxies);


        // Here is where we handle a auction that failed.
        if (auctionState != AllocationAuction.AuctionState.SUCCESS) {
            return false;
        }

        personMultiLayerCycleBox.notifyFullStack();

        return true;
    }

    @NotNull
    private WorkerPool<CycleFactory> getCycleFactoryWorkerPool(TessellationBox<CycleFactory> tessellationBox) {
        Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();
        Set<WorkerDomain<CycleFactory>> tessellationBoxDomains = tessellationBox.getDomains();
        WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
        cycleFactoryWorkerPool.setDomains(tessellationBoxDomains);
        if (this.totalAuctionCounter.get() == 1 && cycleFactoryWorkerPool.countAvailableWorkers() == 0)
            throw new IllegalStateException("Why no workers?");
        return cycleFactoryWorkerPool;
    }


    public void buildCompletedCycles(ServiceProductGroup serviceProductGroup) {

        MultiLayerCycleBox academicLevelBox = cycleBoxRegistryReadOnly.getYearGroupBox(serviceProductGroup);
        List<? extends CycleFactory> academicLevelFactories = cycleFactoryRegistryReadOnly.getFactories(academicLevelBox);

        if (academicLevelBox != null && !academicLevelFactories.isEmpty()) {
            academicLevelFactories.stream().map(CycleFactory::build).forEach(academicLevelBox::add);
        }

        List<MultiLayerCycleBox> intersectingBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(serviceProductGroup);
        buildFactoryList(intersectingBoxList);

        List<MultiLayerCycleBox> formGroupBoxes = cycleBoxRegistryReadOnly.getFormGroupBoxes(serviceProductGroup);
        buildFactoryList(formGroupBoxes);

    }

    private void buildFactoryList(List<MultiLayerCycleBox> multiLayerBoxList) {
        if (!multiLayerBoxList.isEmpty()) {
            for (MultiLayerCycleBox intersectingBox : multiLayerBoxList
            ) {
                List<? extends CycleFactory> intersectingFactories = cycleFactoryRegistryReadOnly.getFactories(intersectingBox);

                if (intersectingFactories.isEmpty()) continue;
                intersectingFactories.stream().map(CycleFactory::build).forEach(intersectingBox::add);
            }
        }
    }

    public void enrollPerson(Person person) {
        SingleLayerCycleBox personSingleLayerCycleBox = cycleBoxRegistryReadOnly.getPersonBox(person);
        if (personSingleLayerCycleBox == null)
            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + person + " in " + cycleBoxRegistryReadOnly);
        List<AbstractCycleBox> cycleBoxHierarchy = new ArrayList<>();
        cycleBoxHierarchy.add(personSingleLayerCycleBox);
        AbstractCycleBox nextParent = personSingleLayerCycleBox.getParent();
        while (nextParent != null) {
            cycleBoxHierarchy.add(nextParent);
            nextParent = nextParent.getParent();
        }
        Set<? extends CycleFactory> collect = new HashSet<>(cycleBoxHierarchy.stream().map(cycleFactoryRegistryReadOnly::getFactories).flatMap(List::stream).toList());
        personSingleLayerCycleBox.getContentsIncludingParents().stream().map(cycleFactoryCanTessellate -> (ServiceProductCycle) cycleFactoryCanTessellate).forEach(lessonCycle -> serviceProductCycleCache.enrollPersonInCycle(person, lessonCycle));
        Map<Boolean, List<ServiceProductCycle>> isCarouselCycleMap = collect.stream().map(CycleFactory::build).collect(Collectors.groupingBy(lessonCycle -> lessonCycle.getCourse().getServiceProductType().getProductBasis().getName().equals(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME)));
        List<ServiceProductCycle> serviceProductCycles = isCarouselCycleMap.get(false);
        List<ServiceProductCycle> carouselCycles = isCarouselCycleMap.get(true);

        if (serviceProductCycles != null) {
            for (ServiceProductCycle serviceProductCycle : serviceProductCycles) {
                serviceProductCycleCache.enrollPersonInCycle(person, serviceProductCycle);
            }
        }
        if (carouselCycles != null) {
            enrollPersonInCarouselCycles(isCarouselCycleMap.get(true), person);
        }
    }

    // TODO Move this data call to the registry, not the builder.
    private void enrollPersonInCarouselCycles(List<ServiceProductCycle> serviceProductCycleList, Person person) {
        if (serviceProductCycleList == null || serviceProductCycleList.isEmpty())
            return;
        Set<ServiceProductCycleSchema> electiveServiceProductCycleSchemaSet = new HashSet<>(personToElectivesMap.get(person));
        if (electiveServiceProductCycleSchemaSet.isEmpty()) return;
        ServiceProductGroup currentServiceProductGroup = personRegistry.getCurrentAcademicLevel(person);
        List<ServiceProductCycle> cyclesFromCarousel = cycleFactoryRegistryReadOnly.getCyclesFromCarousel(currentServiceProductGroup, electiveServiceProductCycleSchemaSet);
        cyclesFromCarousel.forEach(lessonCycleFromCarousel -> {
            if (!lessonCycleFromCarousel.hasPerson(person))
                serviceProductCycleCache.enrollPersonInCycle(person, lessonCycleFromCarousel);

        });
        SingleLayerCycleBox personSingleLayerCycleBox = cycleBoxRegistryReadOnly.getPersonBox(person);
        if (personSingleLayerCycleBox == null)
            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + person + " in " + cycleBoxRegistryReadOnly);

        cyclesFromCarousel.forEach(personSingleLayerCycleBox::add);
    }


    public Map<? extends Person, SingleLayerCycleBox> getPersonBoxesMap() {
        return cycleBoxRegistryReadOnly.getPersonBoxesMap();
    }

    public Map<UserPartyRole, List<ServiceProductCycleSchema>> getPersonToElectivesMap() {
        return personToElectivesMap;
    }

    public void setPersonToElectivesMap(Map<UserPartyRole, List<ServiceProductCycleSchema>> personToElectivesMap) {
        this.personToElectivesMap = personToElectivesMap;
    }
}

