package com.futuredyme.Data.EducationScheduling.School.Builders;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryBuilder;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.School.*;
import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Data.HungarianAuction.Process.AbstractAuctionHouse;
import com.futuredyme.Data.HungarianAuction.Process.AllocationAuction;
import com.futuredyme.Data.HungarianAuction.Process.AuctionHouse;
import com.futuredyme.Data.HungarianAuction.Process.BreadthFirstAuctionHouse;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.AlertLevel;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Development.TimerLogger;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SchoolBuilderDynamic implements RaisePriorityAllocation<CycleFactory>, SchoolBuilderInterface {
    public static final int SO_DOKU_CONDITION = 1;
    private static final int SMALL_TOKEN_SIZE = 1;
    private static final int ZERO_TOKEN_SIZE = 0;
    private final CycleFactoryBuilder cycleFactoryBuilder;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final CycleBoxBuilder cycleBoxBuilder;
    private final AuctionHouse<CycleFactory> auctionHouse = new BreadthFirstAuctionHouse<>();
    private Queue<TessellationBox<CycleFactory>> allocationBoxQueue;

    public SchoolBuilderDynamic(CycleBoxBuilder cycleBoxBuilder, CycleFactoryBuilder cycleFactoryBuilder) {
        this.cycleFactoryBuilder = cycleFactoryBuilder;
        this.cycleFactoryRegistryReadOnly = cycleFactoryBuilder.getCycleFactoryRegistry();
        this.cycleBoxBuilder = cycleBoxBuilder;
        this.cycleBoxRegistryReadOnly = cycleBoxBuilder.getCycleBoxReadQueries();

        cycleBoxBuilder.setRaisePriorityAllocation(this);
    }

    /**
     * 1. Build boxes for all the students, forms, intersecting subjects and year group subjects.
     * 2. Initialise all the cycle factories. <br/>
     * RULES FOR ALLOCATION: <br/>
     * 3. Alert system needs to check both day-height and day breadth availability. <br/>
     * 4. Check from the period perspective - are any periods only able to host a single remaining subject?<br/>
     * 5. Check from the subject perspective - are there any subjects that cannot complete a viable allocation without a specific remaining period?<br/>
     * 6. If none of those conditions are triggered, try to allocate as many subjects at once as possible, at whatever box level is allocating.<br/>
     * 7. Always include at least enough days to allocate a lesson time to every allocation entrant.<br/>
     * 8. Include days in tiers of the remaining availability of lesson times. Stop including tiers when days >= number of entrants.<br/>
     * 9. Each day can only allocate to a single subject in each round. Each subject considers all the available lesson times, and the cost for that day is the lowest cost available on that day to that subject.<br/>
     */
    @Override
    public void buildYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup, List<Set<Course>> electiveChoices, int formGroupSize) {
        TimerLogger timerLogger = new TimerLogger();
        timerLogger.log("Beginning year group allocation: " + yearGroup.toString());

        timerLogger.log("Make the form boxes first.");
        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxBuilder.createFormGroupCycleBoxes(yearGroup, studentsToAllocate, formGroupSize);


        timerLogger.log("Make the Highest Level Box Next.");
        MultiLayerCycleBox<Student> yearGroupCycleBox = generateYearGroupBox(yearGroup);
        formGroupBoxes.forEach(yearGroupCycleBox::alignBox);
        timerLogger.log("Done");

        // Generate intersecting boxes. Inserts into hierarchy between form and year.
        timerLogger.log("Generate partially intersecting cycles and boxes.");
        generateIntersectingBoxes(formGroupBoxes, yearGroup);
        timerLogger.log("Done");

        // Initialise the lowest level factories next.
        timerLogger.log("Initialise the lowest level factories next.");
        initFormGroupCycleFactories(yearGroup, formGroupBoxes);
        timerLogger.log("Done");

        // Initialise the intersecting factories if needed.
        initIntersectingFactories(yearGroup);

        // Initialise the yearGroup cycles.
        timerLogger.log("Generate the yearGroup cycle factories.");
        initYearGroupFactories(yearGroup, electiveChoices);
        timerLogger.log("Done");

        // EnQueue the yearGroup cycles.
        timerLogger.log("Build the factory hierarchy queue");
        this.allocationBoxQueue = new LinkedList<>();
        allocationBoxQueue.add(cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup));

        // EnQueue the intersecting cycles.
        allocationBoxQueue.addAll(cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup));
        // Enqueue the independent cycles.
        timerLogger.log("Done");

        StringBuilder stringBuilder = new StringBuilder();

        allocationBoxQueue.forEach(list -> stringBuilder.append("Next factory list: \n ").append(list).append("\n ---- \n"));

        timerLogger.log(stringBuilder.toString());

        timerLogger.log("Commence allocation");
        while (!allocationBoxQueue.isEmpty()) {
            TessellationBox<CycleFactory> tessellationBox = allocationBoxQueue.poll();
            boolean boxTreeResult = allocateLargeLessonsThisBox(tessellationBox);
            boxTreeResult = allocateSmallLessonsThisBox(tessellationBox) && boxTreeResult;
            if (!boxTreeResult)
                throw new IllegalStateException("And you need error handling for when you reach a box with no viable allocations.");
            auctionHouse.ringFenceCompletedAuctions();
        }

        List<MultiLayerCycleBox<Student>> formGroupBoxesToAllocate = cycleBoxRegistryReadOnly.getFormGroupBoxes(yearGroup);



        allocationBoxQueue.addAll(formGroupBoxesToAllocate);

        while (!allocationBoxQueue.isEmpty()) {
            TessellationBox<CycleFactory> tessellationBox = allocationBoxQueue.poll();
            allocateLargeLessonsThisBox(tessellationBox);
            if (!allocateSmallLessonsThisBox(tessellationBox)) throw new IllegalStateException("Stuck!");
            auctionHouse.ringFenceCompletedAuctions();
        }

        timerLogger.log("Done");

        timerLogger.printLog();


        buildCompletedCycles(yearGroup);

        studentsToAllocate.forEach(this::enrollStudent);
    }

    private boolean allocateLargeLessonsThisBox(TessellationBox<CycleFactory> tessellationBox) {
        List<? extends CycleFactory> factoriesForBox = cycleFactoryRegistryReadOnly.getFactoriesForBox(tessellationBox);

        while (true) {
            int currentTokenSize = factoriesForBox.stream().map(CycleFactory::getMaxUnallocatedTokenSize).max(Comparator.naturalOrder()).orElse(0);
            if (currentTokenSize <= SMALL_TOKEN_SIZE) return true;

            List<CycleFactory> list = new ArrayList<>();
            for (CycleFactory factory : factoriesForBox) {
                if (factory.hasTokensOfSize(currentTokenSize)) {
                    list.add(factory);
                }
            }
            Set<TaskSource<CycleFactory>> taskSources = ((List<? extends CycleFactory>) list).stream().map(cycleFactory -> (TaskSource<CycleFactory>) cycleFactory).collect(Collectors.toSet());

            Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();
            Set<WorkerDomain<CycleFactory>> tessellationBoxDomains = tessellationBox.getDomains();

            WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
            cycleFactoryWorkerPool.setDomains(tessellationBoxDomains);

            /*
            Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels = ((AbstractCycleBox<Person>) tessellationBox).getAlertLevels();
            Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy1 = new HashSet<>(tessellationBox.getUnMappedWorkersFullHierarchy());
            calculateAlertThresholdsForSingletonGroupings(alertLevels, unMappedWorkersFullHierarchy1);
            Set<ProtectedWorkers<CycleFactory>> protectedWorkers = computeProtectedWorkers(taskSources.size(), alertLevels, currentTokenSize);
             */

            auctionHouse.openAuction(cycleFactoryWorkerPool, taskSources, currentTokenSize);

            ((AbstractCycleBox<Person>) tessellationBox).notifyFullStack();



            // Trying to run the algorithm with a tree search instead of queue jumping.
//            checkDomainsForUniqueEmployers(tessellationBox);
        }
    }

    private boolean allocateSmallLessonsThisBox(TessellationBox<CycleFactory> tessellationBox) {

        List<? extends CycleFactory> factoriesForBox = cycleFactoryRegistryReadOnly.getFactoriesForBox(tessellationBox);

        boolean growTree = true;
        boolean extendBranch = true;
        boolean findAlternativeBranch = false;
        boolean resultOfTree = false;
//        AbstractAuctionHouse.AuctionOrientation auctionOrientation = AbstractAuctionHouse.AuctionOrientation.TOP_HEAVY;

        // Is bottom heavy the best default setting, indeed the only reliable way to allocate?
        AbstractAuctionHouse.AuctionOrientation auctionOrientation = AbstractAuctionHouse.AuctionOrientation.BOTTOM_HEAVY;


        while (growTree) {


            AuctionHouse<CycleFactory> auctionHouseThisLoop = this.auctionHouse;

            while (extendBranch) {
                int currentTokenSize = factoriesForBox.stream().map(CycleFactory::getMaxUnallocatedTokenSize).max(Comparator.naturalOrder()).orElse(0);
                if (currentTokenSize == ZERO_TOKEN_SIZE) {
                    resultOfTree = true;
                    growTree = false;
                    break;
                }
                ;

                // Acquiring data to set up a new auction.
                int maxTokensHeld = factoriesForBox.stream()
                        .map(CycleFactory::getUnfulfilledTokens)
                        .map(List::size)
                        .max(Comparator.naturalOrder())
                        .orElse(-1);
                if (maxTokensHeld < 0)
                    throw new IllegalStateException("Where are the tokens???");
                boolean seen = false;
                Integer best = null;
                for (CycleFactory factory : factoriesForBox) {
                    List<EntryToken<CycleFactory>> unfulfilledTokens = factory.getUnfulfilledTokens();
                    Integer integer = unfulfilledTokens.size();
                    if (!integer.equals(maxTokensHeld)) {
                        Integer i = maxTokensHeld - integer;
                        if (!seen || i.compareTo(best) < 0) {
                            seen = true;
                            best = i;
                        }
                    }
                }
                int differenceMaxToNext = seen ? best : -1;


                if (differenceMaxToNext > 1)
                    auctionOrientation = AbstractAuctionHouse.AuctionOrientation.BOTTOM_HEAVY;
//                else auctionOrientation = AbstractAuctionHouse.AuctionOrientation.TOP_HEAVY;


                // 1. Tasks
                List<? extends CycleFactory> cycleFactories = filterFactories(factoriesForBox, currentTokenSize, auctionOrientation, maxTokensHeld);
                Set<TaskSource<CycleFactory>> taskSources = cycleFactories.stream().map(cycleFactory -> (TaskSource<CycleFactory>) cycleFactory).collect(Collectors.toSet());

                // 2. Workers
                Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();
                Set<WorkerDomain<CycleFactory>> tessellationBoxDomains = tessellationBox.getDomains();
                WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
                cycleFactoryWorkerPool.setDomains(tessellationBoxDomains);

                // 3. Alert levels
                /*
                Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels = ((AbstractCycleBox<Person>) tessellationBox).getAlertLevels();
                Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy1 = new HashSet<>(tessellationBox.getUnMappedWorkersFullHierarchy());
                calculateAlertThresholdsForSingletonGroupings(alertLevels, unMappedWorkersFullHierarchy1);
                Set<ProtectedWorkers<CycleFactory>> protectedWorkers = computeProtectedWorkers(taskSources.size(), alertLevels, currentTokenSize);
                 */

                // Holding the auction.
                // CURRENTLY: NO PROTECTED WORKERS. Trying out failfast treesearch instead.
                AllocationAuction.AuctionState auctionState = auctionHouseThisLoop.openAuction(cycleFactoryWorkerPool, taskSources, currentTokenSize);


                // Here is where we handle a auction that failed.
                if (auctionState != AllocationAuction.AuctionState.SUCCESS) {
                    extendBranch = false;
                    auctionHouseThisLoop.rebateTokensForFailedAuction();
                    findAlternativeBranch = true;
                }


                //

                ((AbstractCycleBox<Person>) tessellationBox).notifyFullStack();

                // Tree search
//                checkDomainsForUniqueEmployers(tessellationBox);
            }


            while (findAlternativeBranch) {

                AllocationAuction.AuctionState auctionState = auctionHouseThisLoop.branchFromLastSuccessfulAuction();
                switch (auctionState) {
                    case SUCCESS -> {
                        findAlternativeBranch = false;
                        extendBranch = true;
                    }
                    case FAILURE -> auctionHouseThisLoop.rebateTokensForFailedAuction();

                    case TREE_FAILURE -> {
                        findAlternativeBranch = false;
                        growTree = false;
                    }
                    default -> {
                        throw new IllegalArgumentException("Why returning incomplete state?");
                    }
                }
                ((AbstractCycleBox<Person>) tessellationBox).notifyFullStack();
            }
        }

        return resultOfTree;

    }

    @NotNull
    private static List<? extends CycleFactory> filterFactories(List<? extends CycleFactory> factoriesForBox, int currentTokenSize, AbstractAuctionHouse.AuctionOrientation orientation, int maxTokensHeld) {
        List<? extends CycleFactory> factoryList = new ArrayList<>(factoriesForBox.stream().filter(cycleFactory -> cycleFactory.hasTokensOfSize(currentTokenSize)).toList());
        if (orientation == AbstractAuctionHouse.AuctionOrientation.BOTTOM_HEAVY) {
            factoryList.removeIf(cycleFactory ->
                    !(cycleFactory.getUnfulfilledTokens().size()==maxTokensHeld)
            );
        }
        return factoryList;
    }

    private Set<ProtectedWorkers<CycleFactory>> computeProtectedWorkers(int numberOfAllocationEntrants, Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels, int taskSize) {
        Map<WorkerDomain<CycleFactory>, Set<TaskSource<CycleFactory>>> domainCycleFactorySetMap = new HashMap<>();
        Map<WorkerDomain<CycleFactory>, Set<WorkerGrouping<CycleFactory>>> domainWorkerMap = new HashMap<>();


        int taskBandwidthThisAllocation = numberOfAllocationEntrants * taskSize;
        alertLevels.values().forEach(factoryAlertLevel -> {
            int threshold = factoryAlertLevel.checkThreshold(taskBandwidthThisAllocation);
            if (threshold > 0) {
                Map<WorkerDomain<CycleFactory>, Set<Worker<CycleFactory>>> protectedWorkers = factoryAlertLevel.getProtectedDomainsMap(threshold);
                for (WorkerDomain<CycleFactory> key : protectedWorkers.keySet()
                ) {
                    domainCycleFactorySetMap.computeIfAbsent(key, k -> new HashSet<>()).add(factoryAlertLevel.getAlertOwner());
                    domainWorkerMap.computeIfAbsent(key, k -> new HashSet<>()).addAll(protectedWorkers.get(key).stream().map(cycleFactoryWorker -> (WorkerGrouping<CycleFactory>) new LessonTime((TimetablePeriod) cycleFactoryWorker)).collect(Collectors.toSet()));
                }
            }
        });
        return domainCycleFactorySetMap.keySet().stream().map(key -> new ProtectedWorkers<>(domainWorkerMap.get(key), domainCycleFactorySetMap.get(key))).collect(Collectors.toSet());
    }

    private void calculateAlertThresholdsForSingletonGroupings(Map<CycleFactory, AlertLevel<CycleFactory>> alertLevels, Set<Worker<CycleFactory>> availableWorkers) {
        for (Map.Entry<CycleFactory, AlertLevel<CycleFactory>> alertLevelEntry : alertLevels.entrySet()
        ) {
            AlertLevel<CycleFactory> alertLevel = alertLevelEntry.getValue();
            Comparator<WorkerDomain<CycleFactory>> domainResourceComparator = alertLevel.getDomainResourceComparator(availableWorkers);
            ArrayList<WorkerDomain<CycleFactory>> workerDomainArrayList = new ArrayList<>(alertLevel.getUnusedDomains());
            workerDomainArrayList.sort(domainResourceComparator);

            Set<Worker<CycleFactory>> cumulativeWorkers = new HashSet<>();
            for (int domainNumber = 0; domainNumber < workerDomainArrayList.size(); domainNumber++) {
                Set<Worker<CycleFactory>> workersAtThisThreshold = new HashSet<>(cumulativeWorkers);
                Set<Worker<CycleFactory>> workers = new HashSet<>(workerDomainArrayList.get(domainNumber).workersInThisDomain());
                workers.retainAll(availableWorkers);
                workersAtThisThreshold.addAll(workers);
                cumulativeWorkers.addAll(workers);
                int thresholdLevel = alertLevel.getDomainSurplus() - domainNumber;
                if (thresholdLevel < 0)
                    alertLevel.setThreshold(workersAtThisThreshold, thresholdLevel);
            }
        }
    }

    private void checkDomainsForUniqueEmployers(TessellationBox<CycleFactory> tessellationBox) {
        Map<WorkerDomain<CycleFactory>, Set<CycleFactory>> domainsInThisHierarchy = new HashMap<>();
        if (allocationBoxQueue == null || allocationBoxQueue.isEmpty()) return;
        Set<Integer> remainingTaskSizes = new HashSet<>();

        for (TessellationBox<CycleFactory> tBox : allocationBoxQueue) {
            tBox.getDomains().forEach(cycleFactoryWorkerDomain ->
                    domainsInThisHierarchy.computeIfAbsent(
                            cycleFactoryWorkerDomain,
                            k -> new HashSet<>())
            );
            List<? extends CycleFactory> factoriesForBox = cycleFactoryRegistryReadOnly.getFactoriesForBox(tBox);
            if (factoriesForBox == null || factoriesForBox.isEmpty()) continue;
            for (CycleFactory factory : factoriesForBox
            ) {
                factory.getUnusedDomains()
                        .forEach(cycleFactoryWorkerDomain -> domainsInThisHierarchy.computeIfAbsent(
                                        cycleFactoryWorkerDomain,
                                        k -> new HashSet<>()
                                )
                                .add(factory));
                remainingTaskSizes.addAll(factory.getUnfulfilledTokens().stream().map(EntryToken::size).toList());
            }
        }


        // This test requires much more complicated logic if there are still multiple task sizes to allocate.
        if (remainingTaskSizes.size() > 1) return;

        Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();

        for (Map.Entry<WorkerDomain<CycleFactory>, Set<CycleFactory>> domainWithFactoriesSet :
                domainsInThisHierarchy.entrySet()) {
            // Begin by setting up the sets of data we're checking.
            WorkerDomain<CycleFactory> domain = domainWithFactoriesSet.getKey();
            Set<CycleFactory> cycleFactorySetForThisDomain = domainWithFactoriesSet.getValue();
            Set<WorkerGrouping<CycleFactory>> workerGroupings = new HashSet<>(domain.getAllSubDomains());

            // Make sure we've filter unavailable groupings,
            workerGroupings.removeIf(cycleFactoryWorkerGrouping -> !unMappedWorkersFullHierarchy.containsAll(cycleFactoryWorkerGrouping.getWorkerUnits()));

            // And irrelevant groupings.
            workerGroupings.removeIf(cycleFactoryWorkerGrouping -> !remainingTaskSizes.contains(cycleFactoryWorkerGrouping.getSize()));

            // Within this domain, form a map for each grouping to assess how many factories could still employ that grouping.
            Map<WorkerGrouping<CycleFactory>, Set<CycleFactory>> mapWorkerGroupingsToFactories = workerGroupings.stream().collect(Collectors.toMap(
                    Function.identity(),
                    workerGrouping -> cycleFactorySetForThisDomain.stream().filter(cycleFactory -> cycleFactory.workerGroupingIsFeasible(workerGrouping)).collect(Collectors.toSet())
            ));

            // Then check for any groupings only able to be employed by a single factory.
            boolean modified;
            Set<WorkerGrouping<CycleFactory>> allocatedGroupings = new HashSet<>();
            do {
                modified = false;
                for (WorkerGrouping<CycleFactory> workerGrouping : workerGroupings
                ) {
                    Set<CycleFactory> cycleFactoriesForThisGrouping = mapWorkerGroupingsToFactories.get(workerGrouping);
                    // Conditions:
                    //  1. Only a single factory.
                    if (cycleFactoriesForThisGrouping.size() == SO_DOKU_CONDITION) {
                        CycleFactory singletonFactory = cycleFactoriesForThisGrouping.stream().toList().get(0);
                        singleSoDokuAllocation(singletonFactory, workerGrouping);

                        // Then remove the factory from all the other workerGrouping in the in this domain, and the master set for this domain.
                        // Also note the grouping, to remove from the set afterwards.
                        mapWorkerGroupingsToFactories.values().forEach(set -> set.remove(singletonFactory));
                        cycleFactorySetForThisDomain.remove(singletonFactory);
                        allocatedGroupings.add(workerGrouping);
                        modified = true;
                    }
//                  //  2. Only a single factory per branch.
                    if (cycleFactoriesForThisGrouping.size() > 1) {
                        Set<TessellationBox<CycleFactory>> tessellationBoxSet = cycleFactorySetForThisDomain.stream().map(CycleFactory::getBoxConstrainingCycle).collect(Collectors.toSet());

                        if (tessellationBoxSet.size() == 1) continue;

                        Map<TessellationBox<CycleFactory>, Set<CycleFactory>> boxToFactoriesMap = new HashMap<>();

                        cycleFactorySetForThisDomain.stream().filter(cycleFactory -> cycleFactory.getBoxConstrainingCycle() != null)
                                .forEach(cycleFactory -> {
                                    TessellationBox<CycleFactory> boxConstrainingCycle = cycleFactory.getBoxConstrainingCycle();
                                    boxToFactoriesMap.computeIfAbsent(boxConstrainingCycle, k -> new HashSet<>()).add(cycleFactory);
                                });

                        boxToFactoriesMap.keySet().removeIf(tBox -> boxToFactoriesMap.get(tBox).size() > 1);


                        Set<TessellationBox<CycleFactory>> keySetForBranches = boxToFactoriesMap.keySet();

                        // Only having a single box implies not isolate branches, so ignore the rest of the logic.
                        if (keySetForBranches.size() <= 1) continue;
                        Map<TessellationBox<CycleFactory>, HashSet<TessellationBox<CycleFactory>>> boxBranchesMap = keySetForBranches.stream().collect(Collectors.toMap(
                                tBox -> tBox,
                                tBox -> new HashSet<>()
                        ));
                        for (TessellationBox<CycleFactory> tBox :
                                keySetForBranches) {
                            TessellationBox<CycleFactory> parentBox;
                            parentBox = tBox.getParent();
                            while (parentBox != null) {
                                boxBranchesMap.get(tBox).add(parentBox);
                                parentBox = parentBox.getParent();
                            }
                        }
                        // Compare the branches in the map, and remove any that are equivalent
                        Set<TessellationBox<CycleFactory>> duplicateKeys = new HashSet<>();
                        boxBranchesMap.entrySet().stream()
                                .filter(entry -> entry.getValue().stream().anyMatch(keySetForBranches::contains))
                                .forEach(entry -> {
                                    duplicateKeys.add(entry.getKey());
                                });
                        duplicateKeys.forEach(tBox -> {
                            keySetForBranches.remove(tBox);
                            boxToFactoriesMap.remove(tBox);
                        });

                        if (keySetForBranches.isEmpty()) continue;

                        boxToFactoriesMap.keySet().removeIf(tBox -> boxToFactoriesMap.get(tBox).size() > 1);
                        Set<CycleFactory> isolatedFactorySet = boxToFactoriesMap.values().stream().flatMap(Set::stream).collect(Collectors.toSet());

                        // Allocate the current workerGrouping to each factory that is alone on its branch.
                        boxToFactoriesMap.keySet().forEach(tBox -> this.singleSoDokuAllocation(boxToFactoriesMap.get(tBox).stream().toList().get(0), workerGrouping));
                        cycleFactorySetForThisDomain.removeAll(isolatedFactorySet);
                        mapWorkerGroupingsToFactories.values().forEach(set -> set.removeAll(isolatedFactorySet));
                        allocatedGroupings.add(workerGrouping);
                        modified = true;
                    }

                }
                workerGroupings.removeAll(allocatedGroupings);
                allocatedGroupings.forEach(mapWorkerGroupingsToFactories::remove);

                // Need to repeat the loop if we made any modifications, in case the modification results in a new Su Doku allocation appearing in a set that had been previously checked.
            } while (modified);

            // Finally, check the number of factories that are still able to allocate to this domain, and if we have reached parity, run an allocation for the group.
            Map<TessellationBox<CycleFactory>, List<CycleFactory>> mapBoxesToCycles = cycleFactorySetForThisDomain.stream().filter(cycleFactory -> cycleFactory.getBoxConstrainingCycle() != null).collect(Collectors.groupingBy(CycleFactory::getBoxConstrainingCycle));

            for (TessellationBox<CycleFactory> boxForParityCheck : mapBoxesToCycles.keySet()) {
                List<CycleFactory> cycleFactories = mapBoxesToCycles.get(boxForParityCheck);
                if (workerGroupings.size() == cycleFactories.size())
                    priorityAllocation(new HashSet<>(cycleFactories), workerGroupings, (ResourceMonitor<CycleFactory>) (AbstractCycleBox<Person>) boxForParityCheck);
            }
        }
        ((AbstractCycleBox<Person>) tessellationBox).notifyFullStack();
    }

    private Set<TessellationBox<CycleFactory>> removeDuplicateBranches(Set<TessellationBox<CycleFactory>> keySetForBranches) {


        // Only having a single box implies not isolate branches, so ignore the rest of the logic.
        if (keySetForBranches.size() == 1) {
            keySetForBranches.clear();
            return keySetForBranches;
        }
        Map<TessellationBox<CycleFactory>, HashSet<TessellationBox<CycleFactory>>> boxBranchesMap = keySetForBranches.stream().collect(Collectors.toMap(
                tBox -> tBox,
                tBox -> new HashSet<>()
        ));
        for (TessellationBox<CycleFactory> tBox :
                keySetForBranches) {
            TessellationBox<CycleFactory> parentBox;
            parentBox = tBox.getParent();
            while (parentBox != null) {
                boxBranchesMap.get(tBox).add(parentBox);
                parentBox = parentBox.getParent();
            }
        }
        // Compare the branches in the map, and remove any that are equivalent
        Set<TessellationBox<CycleFactory>> duplicateKeys = new HashSet<>();
        boxBranchesMap.entrySet().stream()
                .filter(entry -> entry.getValue().stream().anyMatch(keySetForBranches::contains))
                .forEach(entry -> {
                    duplicateKeys.add(entry.getKey());
                });
        duplicateKeys.forEach(keySetForBranches::remove);
        return keySetForBranches;
    }

    @Override
    public void singleSoDokuAllocation(CycleFactory singletonFactory, WorkerGrouping<CycleFactory> singletonWorkerGrouping) {
        TaskBatch<CycleFactory> cycleFactoryTaskBatch = new TaskBatch<>(Set.of(singletonFactory.getTaskOfSize(singletonWorkerGrouping.getSize())));

        WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(singletonWorkerGrouping.getWorkerUnits());
        cycleFactoryWorkerPool.addValidWorkerGroupings(Set.of(singletonWorkerGrouping));

        auctionHouse.suDokuAuction(cycleFactoryWorkerPool, cycleFactoryTaskBatch);
    }

    private void buildCompletedCycles(YearGroup yearGroup) {

        MultiLayerCycleBox<Student> yearGroupBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        List<? extends CycleFactory> yearGroupFactories = cycleFactoryRegistryReadOnly.getFactoriesForBox(yearGroupBox);

        if (yearGroupBox != null && !yearGroupFactories.isEmpty()) {
            yearGroupFactories.stream().map(CycleFactory::build).forEach(yearGroupBox::add);
        }

        List<MultiLayerCycleBox<Student>> intersectingBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
        buildFactoryList(intersectingBoxList);

        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxRegistryReadOnly.getFormGroupBoxes(yearGroup);
        buildFactoryList(formGroupBoxes);

    }

    private void buildFactoryList(List<MultiLayerCycleBox<Student>> multiLayerBoxList) {
        if (!multiLayerBoxList.isEmpty()) {
            for (MultiLayerCycleBox<Student> intersectingBox : multiLayerBoxList
            ) {
                List<? extends CycleFactory> intersectingFactories = cycleFactoryRegistryReadOnly.getFactoriesForBox(intersectingBox);

                if (intersectingFactories.isEmpty()) continue;
                intersectingFactories.stream().map(CycleFactory::build).forEach(intersectingBox::add);
            }
        }
    }

    private List<CycleFactory> retrieveYearGroupFactories(YearGroup yearGroup) {
        MultiLayerCycleBox<Student> yearGroupCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        return cycleFactoryRegistryReadOnly.getFactoriesForBox(yearGroupCycleBox).stream().map(singleCycleFactory -> (CycleFactory) singleCycleFactory).toList();
    }

    private void initIntersectingFactories(YearGroup yearGroup) {
        List<MultiLayerCycleBox<Student>> intersectingCycleBoxList = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
        if (intersectingCycleBoxList.isEmpty()) return;
        cycleFactoryBuilder.createIntersectingFactories(yearGroup, intersectingCycleBoxList);
    }

    /**
     * <p style="font-size: 14px">
     * Currently works in a linear fashion, allocating the highest level cycles first.
     * This is running into issues when there are cycles further down the hierarchy that need a high number of domains.
     * <p>
     * <ul>
     *     <li>
     *      The CycleBox itself needs a mechanism to alert the allocation process when domain scarcity arises.
     *     </li>
     *     <li>
     *      The allocation process needs to become reactive and only use the linear path as a default.
     *      </li>
     * </ul>
     */


    @NotNull
    private MultiLayerCycleBox<Student> generateYearGroupBox(YearGroup yearGroup) {
        MultiLayerCycleBox<Student> yearGroupBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        if (yearGroupBox == null) {
            yearGroupBox = cycleBoxBuilder.createYearGroupBox(yearGroup);
        }
        return yearGroupBox;
    }

    private void initYearGroupFactories(YearGroup yearGroup, List<Set<Course>> electiveChoices) {
        MultiLayerCycleBox<Student> yearGroupCycleBox = cycleBoxRegistryReadOnly.getYearGroupBox(yearGroup);
        cycleFactoryBuilder.inputFixedCycles(yearGroup, yearGroupCycleBox);
        List<CycleFactory> yearGroupFactories = new ArrayList<>(cycleFactoryBuilder.initObligatoryFactories(yearGroup, yearGroupCycleBox, AllocationType.YEAR_GROUP));
        if (!electiveChoices.isEmpty()) {
            List<CarouselFactory> carouselCycleList = cycleFactoryBuilder.initCarouselFactories(yearGroup, electiveChoices);
        }


    }

    private List<List<CycleFactory>> buildAllocationHierarchy(List<CycleFactory> cycleFactoryList) {
        List<List<CycleFactory>> allocationQueue = new ArrayList<>();
        Map<Integer, Set<CycleFactory>> taskSizeGroupingMap = new HashMap<>();

        Set<Integer> setOfTaskSizes = cycleFactoryList.stream()
                .map(CycleFactory::getUnfulfilledTokens)
                .flatMap(List::stream).map(EntryToken::size)
                .collect(Collectors.toSet());

        setOfTaskSizes.forEach(taskSize -> {
            Set<CycleFactory> cycleFactorySet = cycleFactoryList.stream()
                    .filter(cycleFactory -> cycleFactory.hasTokensOfSize(taskSize))
                    .collect(Collectors.toSet());
            taskSizeGroupingMap.put(taskSize, cycleFactorySet);
        });


        setOfTaskSizes.stream().sorted((size1, size2) -> size2 - size1).forEach(taskSize -> {
            Map<Integer, List<CycleFactory>> taskNumberHierarchyMap = taskSizeGroupingMap.get(taskSize).stream().collect(Collectors.groupingBy(cycleFactory -> cycleFactory.countTokensOfSize(taskSize)));
            taskNumberHierarchyMap.keySet().stream().sorted((integer1, integer2) -> integer2 - integer1).forEach(taskNumberCount ->
                    allocationQueue.add(taskNumberHierarchyMap.get(taskNumberCount))
            );
        });

        return allocationQueue;
    }

    private void generateIntersectingBoxes(List<MultiLayerCycleBox<Student>> formGroupBoxes, YearGroup yearGroup) {
        int numberOfIntersectingBoxes = cycleFactoryBuilder.computeNumberOfIntersectingBoxes(yearGroup, formGroupBoxes);
        List<MultiLayerCycleBox<Student>> intersectingCycleBoxList = cycleBoxBuilder.createIntersectingCyclesBoxes(yearGroup, numberOfIntersectingBoxes);
    }

    private List<List<CycleFactory>> retrieveIntersectingFactories(YearGroup yearGroup) {
        List<MultiLayerCycleBox<Student>> intersectingBoxes = cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroup);
        if (intersectingBoxes.isEmpty()) return new ArrayList<>();

        List<List<CycleFactory>> intersectingQueue = new ArrayList<>();

        for (MultiLayerCycleBox<Student> intersectingBox : intersectingBoxes
        ) {
            List<CycleFactory> intersectingFactories = cycleFactoryRegistryReadOnly.getFactoriesForBox(intersectingBox).stream()
                    .map(singleCycleFactory -> (CycleFactory) singleCycleFactory)
                    .toList();
            if (intersectingFactories.isEmpty()) continue;
            intersectingQueue.addAll(buildAllocationHierarchy(intersectingFactories));
        }
        return intersectingQueue;
    }

    private void initFormGroupCycleFactories(YearGroup yearGroup, List<MultiLayerCycleBox<Student>> formGroupBoxes) {
        for (MultiLayerCycleBox<Student> formGroupBox : formGroupBoxes) {
            // Init the independent factories.
            cycleFactoryBuilder.initObligatoryFactories(yearGroup, formGroupBox, AllocationType.INDEPENDENT);

        }

    }

    private List<List<CycleFactory>> retrieveFormGroupFactories(YearGroup yearGroup) {
        List<List<CycleFactory>> formFactoryQueue = new ArrayList<>();
        List<MultiLayerCycleBox<Student>> formGroupBoxes = cycleBoxRegistryReadOnly.getFormGroupBoxes(yearGroup);

        // Create the Form Group Factory Lists.
        for (MultiLayerCycleBox<Student> formGroupBox : formGroupBoxes) {
            List<CycleFactory> formGroupCycleList = cycleFactoryRegistryReadOnly.getFactoriesForBox(formGroupBox).stream().map(cycleFactory -> (CycleFactory) cycleFactory).toList();
            formFactoryQueue.add(formGroupCycleList);
        }

        return formFactoryQueue;

    }

    @Override
    public void priorityAllocation(Set<CycleFactory> priorityFactories, Set<WorkerGrouping<CycleFactory>> specifiedWorkerGroupings, ResourceMonitor<CycleFactory> requestSource) {
        WorkerGrouping<CycleFactory> cycleFactoryWorkerGrouping = specifiedWorkerGroupings.stream().toList().get(0);
        List<TaskRequest<CycleFactory>> taskRequestList = priorityFactories.stream()
                .map(cycleFactory -> cycleFactory.getTaskOfSize(cycleFactoryWorkerGrouping.getSize()))
                .toList();

        TaskBatch<CycleFactory> priorityTaskBatch = new TaskBatch<>(taskRequestList);

        // Create the Year Group task pool.
        WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(specifiedWorkerGroupings.stream().map(WorkerGrouping::getWorkerUnits).flatMap(Set::stream).collect(Collectors.toSet()));
        cycleFactoryWorkerPool.addValidWorkerGroupings(specifiedWorkerGroupings);

        auctionHouse.suDokuAuction(cycleFactoryWorkerPool, priorityTaskBatch);
    }

    private void enrollStudent(Student student) {
        SingleLayerCycleBox<Student> studentSingleLayerCycleBox = cycleBoxRegistryReadOnly.getStudentBox(student);
        if (studentSingleLayerCycleBox == null)
            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + student + " in " + cycleBoxRegistryReadOnly);
        Map<Boolean, List<LessonCycle>> isCarouselCycleMap = studentSingleLayerCycleBox.getContentsIncludingParents().stream().map(tessellates -> (LessonCycle) tessellates).collect(Collectors.groupingBy(lessonCycle -> lessonCycle.getCourse().getCurriculum().academicSubject().equals(CarouselFactory.CAROUSEL)));
        isCarouselCycleMap.get(false).forEach(lessonCycle -> cycleFactoryBuilder.enrollStudent(lessonCycle, student));
        enrollStudentInCarouselCycles(isCarouselCycleMap.get(true), student);
    }

    private void enrollStudentInCarouselCycles(List<LessonCycle> lessonCycleList, Student student) {
        if (lessonCycleList == null || lessonCycleList.isEmpty())
            return;
        Set<Course> electives = student.getElectives();
        List<LessonCycle> cyclesFromCarousel = cycleFactoryBuilder.getCyclesFromCarousel(student.getCurrentYearGroup(), electives);
        cyclesFromCarousel.forEach(lessonCycleFromCarousel -> {
            if (!lessonCycleFromCarousel.hasStudent(student))
                cycleFactoryBuilder.enrollStudent(lessonCycleFromCarousel, student);

        });
        SingleLayerCycleBox<Student> studentSingleLayerCycleBox = cycleBoxRegistryReadOnly.getStudentBox(student);
        if (studentSingleLayerCycleBox == null)
            throw new IllegalStateException("Could not find SingleLayerCycleBox for " + student + " in " + cycleBoxRegistryReadOnly);

        cyclesFromCarousel.forEach(studentSingleLayerCycleBox::add);
    }

    @Override
    public Map<? extends Person, SingleLayerCycleBox<? extends Person>> getPersonBoxesMap() {
        return cycleBoxRegistryReadOnly.getPersonBoxesMap();
    }

    private Map<Integer, List<CycleFactory>> getTaskSizeHierarchy(List<CycleFactory> cycleFactoryList) {
        return cycleFactoryList.stream().collect(Collectors.groupingBy(CycleFactory::getMaxUnallocatedTokenSize));
    }
}

