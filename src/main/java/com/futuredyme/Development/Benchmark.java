package com.futuredyme.Development;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.LessonCycle;
import com.futuredyme.Data.EducationScheduling.LessonCycleClique;
import com.futuredyme.Data.EducationScheduling.LessonCycleGraph;
import com.futuredyme.Data.Registry.LessonCycles;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Sandbox.RandomLessonCycles;
import com.futuredyme.Utils.Collatz;
import com.futuredyme.Utils.HashUtils;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class Benchmark {
    private static final Random rand = new Random();
    public static void testCachedPhaseRetrieval(TimetableQuery timetableQuery){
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

        ArrayList<TimetablePeriod> randomPeriods = new ArrayList<>();
        ArrayList<Integer> randomSeeds = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            int seed = Math.abs(rand.nextInt(0, 1209600));
            randomSeeds.add(seed);
            double phase = Collatz.mantissaBase2(seed);
            TimetablePeriod randomPeriod = timetableQuery.timetablePeriodFromPhase(phase);
            randomPeriods.add(randomPeriod);
        }

        System.out.println("Starting phase cache bulk retrieval test...");
        now = LocalTime.now();
        for (int i = 0; i < 1000000; i++) {

            timetableQuery.getPhaseDifference(randomPeriods.get(i%70),randomPeriods.get(i%70+1));

        }
        then = LocalTime.now();
        System.out.println("Retrieval test complete! Phase: ");
        Duration cacheRetrievalTime = Duration.between(now, then);
        System.out.println("Phase retrieval time: " + cacheRetrievalTime.toNanos()/1000000 + "ns per value");
    }

    public static void testRandomPhasePeriodDistribution(TimetableQuery timetableQuery){

        Map<Integer, TimetablePeriod> seedsToPeriodsMap = randomSeedMap(timetableQuery);



//
//        System.out.println(seedsInWeek1);
//        System.out.println("Random periods in week 1: " + numInWeek1);
//
//        System.out.println(seedsInWeek2);
//        System.out.println("Random periods in week 2: " + numInWeek2);

    }

    private static Map<Integer, TimetablePeriod> randomSeedMap(TimetableQuery timetableQuery){
        ArrayList<TimetablePeriod> randomPeriods = new ArrayList<>();
        ArrayList<Integer> randomSeeds = new ArrayList<>();

        Map<Integer, TimetablePeriod> map = new HashMap<>();

        for (int i = 0; i < 100; i++) {
            int seed = Math.abs(rand.nextInt(0, 1209600));
            double phase = Collatz.mantissaBase2(seed);
            TimetablePeriod period = timetableQuery.timetablePeriodFromPhase(phase);
            map.put(seed, period);
        }

        return map;
    }

    public static void tokenAuctionSeries(
            TimetableQuery queryEngine,
            int howManyToRun,
            LessonCycles cycleRegistry) {
        LocalTime then = LocalTime.now();
        RandomLessonCycles.generateViaTokenAuction(queryEngine, howManyToRun, cycleRegistry);
        LocalTime now = LocalTime.now();
        Duration timeForAllocations = Duration.between(then, now);
        long timePerAllocation = timeForAllocations.toNanos() / howManyToRun;
        System.out.println("Time taken per allocation = " + timePerAllocation + "ns");
    }

    public static void benchmarkCliques(Map<AcademicSubject, Set<LessonCycle>> groupedCycles) {
        var firstKey = groupedCycles.keySet().stream().findFirst();

        if (firstKey.isPresent()) {
            AcademicSubject academicSubjectKey = firstKey.get();
            var firstSubjectSet = groupedCycles.get(academicSubjectKey).stream().map(cycle -> (CanTessellate<TimetablePeriod>) cycle).collect(Collectors.toSet());
            LessonCycleGraph firstGraph;
            firstGraph = new LessonCycleGraph(firstSubjectSet);
            var cliques = firstGraph.getBalancedCliques();
            System.out.println("Number of cliques created: " + cliques.size());
            var periodsAcrossAllCliques = cliques.stream().mapToInt(LessonCycleClique::sizeInU).sum();
            System.out.println("Periods across all cliques: " + periodsAcrossAllCliques);
            System.out.println(" ");
//            cliques.forEach(lessonCycleClique -> {
//                    System.out.println("Clique has " + lessonCycleClique.nodeCount() + " nodes with a total of " + lessonCycleClique.sizeInU() + " periods.");
//                        System.out.println(lessonCycleClique);
//        }
//            );

        }
    }

}
