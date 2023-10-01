package com.futuredyme.Development;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.*;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.CycleDivision;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Sandbox.SubjectName;
import com.futuredyme.Utils.CartesianProduct;
import com.futuredyme.Utils.HashUtils;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Benchmark {
    private static final Random rand = new Random();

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

        ArrayList<CycleDivision> randomPeriods = new ArrayList<>();
        ArrayList<Integer> randomSeeds = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            int seed = Math.abs(rand.nextInt(0, 1209600));
            randomSeeds.add(seed);
            CycleDivision randomPeriod = timetableQuery.getIdealPeriod(seed);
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

        Map<Integer, CycleDivision> seedsToPeriodsMap = randomSeedMap(timetableQuery);


//
//        System.out.println(seedsInWeek1);
//        System.out.println("Random periods in week 1: " + numInWeek1);
//
//        System.out.println(seedsInWeek2);
//        System.out.println("Random periods in week 2: " + numInWeek2);

    }

    private static Map<Integer, CycleDivision> randomSeedMap(TimetableQuery timetableQuery) {
        ArrayList<CycleDivision> randomPeriods = new ArrayList<>();
        ArrayList<Integer> randomSeeds = new ArrayList<>();

        Map<Integer, CycleDivision> map = new HashMap<>();

        for (int i = 0; i < 100; i++) {
            int seed = Math.abs(rand.nextInt(0, 1209600));
            CycleDivision period = timetableQuery.getIdealPeriod(seed);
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


    public static void benchmarkFacultySizeEfficiency(TimetableQuery queryEngine, LessonCycleRegistry cycleRegistry) {

        Set<String> nonBenchmarkedSubjects = Set.of(SubjectName.GAMES.toString(),
                SubjectName.FORM_PERIOD.toString(),
                SubjectName.LEARNING_DEVELOPMENT.toString(),
                SubjectName.REGISTRATION.toString()
        );

//        System.out.println("Cycles generated. Beginning tessellation.");

        ArrayList<TessellationBox<CycleFactory>> masterTeacherBoxList = new ArrayList<>();

        Map<AcademicSubject, Set<LessonCycle>> groupedCycles = cycleRegistry.stream()
                .collect(Collectors.groupingBy(LessonCycle::getSubject, Collectors.toSet()
                        )
                );

        for (AcademicSubject key : groupedCycles.keySet()
        ) {

            if (key.equals(CarouselFactory.CAROUSEL)) continue;

            if (nonBenchmarkedSubjects.contains(key.subjectName())) continue;

            Set<LessonCycle> nextSubjectSet = groupedCycles.get(key);

            List<LessonCycle> cyclesList = new ArrayList<>(nextSubjectSet);
            List<LessonCycle> lessonCycles = nextSubjectSet.stream()
                    .filter(lessonCycle -> lessonCycle.getRequiredTeachersNumber() > 0)
                    .toList();
            for (LessonCycle lessonCycle : lessonCycles
            ) {
                float requiredTeachersNumber = lessonCycle.getRequiredTeachersNumber();
                for (int teacher = 1; teacher < requiredTeachersNumber; teacher++) {
                    cyclesList.add(lessonCycle);
                }
            }
            System.out.println("Number of periods in " + cyclesList.size() + " " + key + " cycles: " + cyclesList.stream().mapToInt(LessonCycle::getNumPeriods).sum());
            List<CanTessellate<CycleFactory>> nextUntessellatedList = new ArrayList<>(cyclesList);
            CycleBoxTessellator myFirstTessellator = new CycleBoxTessellator(key, queryEngine);
            System.out.println("Beginning Tessellation");
            if (myFirstTessellator.solve(nextUntessellatedList)) {
                Set<TessellationBox<CycleFactory>> boxTessellatorSet = myFirstTessellator.getTessellatedItems();
                int numBoxes = boxTessellatorSet.size();
                System.out.println("Number of boxes created: " + numBoxes);
                Set<MultiLayerCycleBox<Person>> subjectCycleBoxSet = boxTessellatorSet
                        .stream()
                        .map(timetablePeriodTessellationBox -> (MultiLayerCycleBox<Person>) timetablePeriodTessellationBox)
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
        List<AcademicSubject> allSubjects = lessonCyclesSnapshot.getAllSubjects();
        Set<CycleDivision> allPeriods = timetableQuery.getAllPeriods();
        System.out.println("Max concurrency per subject:");
        for (AcademicSubject academicSubject : allSubjects) {
            boolean seen = false;
            Integer best = null;
            for (CycleDivision cycleDivision : allPeriods) {
                Integer concurrency = lessonCyclesSnapshot.getConcurrency(academicSubject, cycleDivision);
                if (!seen || concurrency.compareTo(best) > 0) {
                    seen = true;
                    best = concurrency;
                }
            }
            Integer maxConcurrency = seen ? best : 0;
            System.out.println(academicSubject + " - " + maxConcurrency);
        }
    }

    public static void phaseBenchMarks(Timetable juddTimetableConstants) {
        // Further Testing on Phase Calculations
        TimetableQuery timetableQuery = new TimetableQuery(juddTimetableConstants);
        Map<CycleDivision, Double> phaseMap = timetableQuery.getAllPeriods()
                .stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        timetableQuery::getPhase
                ));

        timetableQuery.getAllPeriods().stream().sorted().forEach(timetablePeriod -> System.out.println(timetablePeriod + " has phase: " + phaseMap.get(timetablePeriod)));
        CartesianProduct<CycleDivision> timetablePeriodCartesianProduct = new CartesianProduct<>(List.of(timetableQuery.getAllPeriods().stream().sorted().toList(), timetableQuery.getAllPeriods().stream().sorted().toList()));
        while (timetablePeriodCartesianProduct.hasNextList()) {
            List<CycleDivision> nextList = timetablePeriodCartesianProduct.getNextList();
            CycleDivision period1 = nextList.get(0);
            CycleDivision period2 = nextList.get(1);
            if (timetableQuery.getPhaseDifference(period1, period2) > 0.5)
                System.out.println("Phase difference greater than 0.5: " + period1 + period2);
        }
    }

    public static void moreProximityBenchMarking(Timetable juddTimetableConstants) {
        List<CycleDivision> list = juddTimetableConstants.stream().toList();

        CartesianProduct<CycleDivision> timetablePeriodCartesianProduct = new CartesianProduct<>(List.of(list, list));

        TimetableQuery timetableQuery = new TimetableQuery(juddTimetableConstants);

        while (timetablePeriodCartesianProduct.hasNextList()) {
            List<CycleDivision> nextList = timetablePeriodCartesianProduct.getNextList();
            CycleDivision cycleDivision1 = nextList.get(0);
            CycleDivision cycleDivision2 = nextList.get(1);
            boolean violation = timetableQuery.proximityViolation(cycleDivision1, cycleDivision2, Duration.ofHours(12));
            if (cycleDivision1.getZeroIndexedCycleDay() == (cycleDivision2.getZeroIndexedCycleDay()) &&
                    !violation) {
                System.out.println("Violation? " + cycleDivision1 + cycleDivision2 + violation);
                timetableQuery.proximityViolation(cycleDivision1, cycleDivision2, Duration.ofHours(12));
            }
        }
    }
}
