package com.futuredyme.Data.EducationScheduling.DataAnalysis;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CategoryBandwidthToken;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.SubjectConcurrencySnapshot;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.TessellationSolver;
import com.futuredyme.Sandbox.SubjectName;
import com.futuredyme.Utils.CartesianProduct;
import com.futuredyme.Utils.HashUtils;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME;

public class Benchmark {
    private static final Random rand = new Random();
    private static final int ARBITRARY_JUDD_CONTACT_TIME_LIMIT = 55;

    public static void testCachedPhaseRetrieval(TimetableQuery timetableQuery) {
        var allPeriods = timetableQuery.getAvailablePeriods(new HashSet<>()).toList();

        LocalTime now;
        LocalTime then;


        var period1 = allPeriods.get(rand.nextInt(0, 69));
        var period2 = allPeriods.get(rand.nextInt(0, 69));
        System.out.println("Starting hash test...");
        now = LocalTime.now();
        int hash = HashUtils.orderInvariantHash(period1, period2);
        then = LocalTime.now();
        System.out.println("Hash test complete! Hash:" + hash);
        Duration hashingTime = Duration.between(now, then);
        System.out.println("Invariant Hashing Time in: " + hashingTime.toNanos() + "ns");

        ArrayList<CycleSubSpan> randomPeriods = new ArrayList<>();
        ArrayList<Integer> randomSeeds = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            int seed = Math.abs(rand.nextInt(0, 1209600));
            randomSeeds.add(seed);
            CycleSubSpan randomPeriod = timetableQuery.getIdealPeriod(seed);
            randomPeriods.add(randomPeriod);
        }

        System.out.println("Starting phase cache bulk retrieval test...");
        now = LocalTime.now();
        for (int i = 0; i < 1000000; i++) {

            timetableQuery.getPhaseDifference(randomPeriods.get(i % 70), randomPeriods.get(i % 70 + 1));

        }
        then = LocalTime.now();
        System.out.println("Retrieval test complete! Phase: ");
        Duration cacheRetrievalTime = Duration.between(now, then);
        System.out.println("Phase retrieval time: " + cacheRetrievalTime.toNanos() / 1000000 + "ns per value");
    }

    public static void testRandomPhasePeriodDistribution(TimetableQuery timetableQuery) {

        Map<Integer, CycleSubSpan> seedsToPeriodsMap = randomSeedMap(timetableQuery);


//
//        System.out.println(seedsInWeek1);
//        System.out.println("Random periods in week 1: " + numInWeek1);
//
//        System.out.println(seedsInWeek2);
//        System.out.println("Random periods in week 2: " + numInWeek2);

    }

    private static Map<Integer, CycleSubSpan> randomSeedMap(TimetableQuery timetableQuery) {
        ArrayList<CycleSubSpan> randomPeriods = new ArrayList<>();
        ArrayList<Integer> randomSeeds = new ArrayList<>();

        Map<Integer, CycleSubSpan> map = new HashMap<>();

        for (int i = 0; i < 100; i++) {
            int seed = Math.abs(rand.nextInt(0, 1209600));
            CycleSubSpan period = timetableQuery.getIdealPeriod(seed);
            map.put(seed, period);
        }

        return map;
    }

//    public static void tokenAuctionSeries(
//            TimetableQuery queryEngine,
//            int howManyToRun,
//            LessonCycles cycleRegistry) {
//        LocalTime then = LocalTime.now();
//        RandomLessonCycles.generateViaTokenAuction(queryEngine, howManyToRun, cycleRegistry);
//        LocalTime now = LocalTime.now();
//        Duration timeForAllocations = Duration.between(then, now);
//        long timePerAllocation = timeForAllocations.toNanos() / howManyToRun;
//        System.out.println("Time taken per allocation = " + timePerAllocation + "ns");
//    }


    public static void benchmarkFacultySizeEfficiency(TimetableQuery queryEngine, ServiceProductCycleCache cycleRegistry) {

        Set<String> nonBenchmarkedSubjects = Set.of(SubjectName.GAMES.toString(),
                SubjectName.FORM_PERIOD.toString(),
                SubjectName.LEARNING_DEVELOPMENT.toString(),
                SubjectName.REGISTRATION.toString()
        );

//        System.out.println("Cycles generated. Beginning tessellation.");

        ArrayList<TessellationBox<CycleFactory>> masterTeacherBoxList = new ArrayList<>();

        Map<ServiceProductCategory, Set<ServiceProductCycle>> groupedCycles = cycleRegistry.stream()
                .collect(Collectors.groupingBy(ServiceProductCycle::getSubject, Collectors.toSet()
                        )
                );

        for (ServiceProductCategory key : groupedCycles.keySet()
        ) {

            if (key.getName().equals(CAROUSEL_SERVICE_PRODUCT_CATEGORY_NAME)) continue;

            if (nonBenchmarkedSubjects.contains(key.getName())) continue;

            Set<ServiceProductCycle> nextSubjectSet = groupedCycles.get(key);

            Set<CategoryBandwidthToken> tokenSet = new HashSet<>();

            List<ServiceProductCycle> cyclesList = new ArrayList<>(nextSubjectSet);
            List<ServiceProductCycle> serviceProductCycles = nextSubjectSet.stream()
                    .filter(lessonCycle -> lessonCycle.getCategoryBandwidthToken().getValue() > 0)
                    .toList();
            for (ServiceProductCycle serviceProductCycle : serviceProductCycles
            ) {
                CategoryBandwidthToken categoryBandwidthToken = serviceProductCycle.getCategoryBandwidthToken();
                if (!tokenSet.contains(categoryBandwidthToken)) {
                float requiredTeachersNumber = categoryBandwidthToken.getValue();
                for (int teacher = 1; teacher < requiredTeachersNumber; teacher++) {
                    cyclesList.add(serviceProductCycle.shallowCopyThisCycle());
                }
                tokenSet.add(categoryBandwidthToken);
                }
            }
            System.out.println("Number of periods in " + cyclesList.size() + " " + key + " cycles: " + cyclesList.stream().mapToInt(ServiceProductCycle::getSize).sum());
            List<CanTessellate<CycleFactory>> nextUntessellatedList = new ArrayList<>(cyclesList);
            TessellationSolver<CycleFactory> myFirstTessellator = new CycleBoxTessellatorV2(key, queryEngine);
            System.out.println("Beginning Tessellation");
            if (myFirstTessellator.solve(nextUntessellatedList, ARBITRARY_JUDD_CONTACT_TIME_LIMIT)) {
                Set<TessellationBox<CycleFactory>> boxTessellatorSet = myFirstTessellator.getTessellatedItems();
                int numBoxes = boxTessellatorSet.size();
                System.out.println("Number of boxes created: " + numBoxes);
                Set<MultiLayerCycleBox> subjectCycleBoxSet = boxTessellatorSet
                        .stream()
                        .map(timetablePeriodTessellationBox -> (MultiLayerCycleBox) timetablePeriodTessellationBox)
                        .collect(Collectors.toSet());
                int numOfPeriods = subjectCycleBoxSet.stream().map(MultiLayerCycleBox::getContents).mapToInt(set -> set.stream().mapToInt(CanTessellate::getSize).sum()).sum();
                System.out.println("Number of periods in the box set: " + numOfPeriods);
                System.out.println("Ratio periods per box: " + (numOfPeriods / numBoxes));
                System.out.println(" ");
                masterTeacherBoxList.addAll(boxTessellatorSet);
            }


        }
            System.out.println("Total faculty size: " + masterTeacherBoxList.size());
    }

    public static void peakConcurrencyPerDepartment(SubjectConcurrencySnapshot lessonCyclesSnapshot, TimetableQuery timetableQuery) {
        List<ServiceProductCategory> allSubjects = lessonCyclesSnapshot.getAllSubjects();
        Set<CycleSubSpan> allPeriods = timetableQuery.getAllPeriods();
        System.out.println("Max concurrency per subject:");
        for (ServiceProductCategory serviceProductCategory : allSubjects) {
            boolean seen = false;
            Integer best = null;
            for (CycleSubSpan cycleSubSpan : allPeriods) {
                Integer concurrency = lessonCyclesSnapshot.getConcurrency(serviceProductCategory, cycleSubSpan);
                if (!seen || concurrency.compareTo(best) > 0) {
                    seen = true;
                    best = concurrency;
                }
            }
            Integer maxConcurrency = seen ? best : 0;
            System.out.println(serviceProductCategory + " - " + maxConcurrency);
        }
    }

    public static void phaseBenchMarks(Cycle juddCycleConstants) {
        // Further Testing on Phase Calculations
        TimetableQuery timetableQuery = new TimetableQuery(juddCycleConstants);
        Map<CycleSubSpan, Double> phaseMap = timetableQuery.getAllPeriods()
                .stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        timetableQuery::getPhase
                ));

        timetableQuery.getAllPeriods().stream().sorted().forEach(timetablePeriod -> System.out.println(timetablePeriod + " has phase: " + phaseMap.get(timetablePeriod)));
        CartesianProduct<CycleSubSpan> timetablePeriodCartesianProduct = new CartesianProduct<>(List.of(timetableQuery.getAllPeriods().stream().sorted().toList(), timetableQuery.getAllPeriods().stream().sorted().toList()));
        while (timetablePeriodCartesianProduct.hasNextList()) {
            List<CycleSubSpan> nextList = timetablePeriodCartesianProduct.getNextList();
            CycleSubSpan period1 = nextList.get(0);
            CycleSubSpan period2 = nextList.get(1);
            if (timetableQuery.getPhaseDifference(period1, period2) > 0.5)
                System.out.println("Phase difference greater than 0.5: " + period1 + period2);
        }
    }

    public static void moreProximityBenchMarking(Cycle juddCycleConstants) {
        List<CycleSubSpan> list = juddCycleConstants.stream().toList();

        CartesianProduct<CycleSubSpan> timetablePeriodCartesianProduct = new CartesianProduct<>(List.of(list, list));

        TimetableQuery timetableQuery = new TimetableQuery(juddCycleConstants);

        while (timetablePeriodCartesianProduct.hasNextList()) {
            List<CycleSubSpan> nextList = timetablePeriodCartesianProduct.getNextList();
            CycleSubSpan cycleSubSpan1 = nextList.get(0);
            CycleSubSpan cycleSubSpan2 = nextList.get(1);
            boolean violation = timetableQuery.proximityViolation(cycleSubSpan1, cycleSubSpan2, Duration.ofHours(12));
            if (cycleSubSpan1.getZeroIndexedCycleDay() == (cycleSubSpan2.getZeroIndexedCycleDay()) &&
                    !violation) {
                System.out.println("Violation? " + cycleSubSpan1 + cycleSubSpan2 + violation);
                timetableQuery.proximityViolation(cycleSubSpan1, cycleSubSpan2, Duration.ofHours(12));
            }
        }
    }
}
