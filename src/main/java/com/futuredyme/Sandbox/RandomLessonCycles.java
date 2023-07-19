package com.futuredyme.Sandbox;

import com.futuredyme.Data.Auction.Buyer;
import com.futuredyme.Data.Auction.PascalsAuctionHouse;
import com.futuredyme.Data.Auction.TokenEntryAuction;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.LessonCycle;
import com.futuredyme.Data.EducationScheduling.LessonCycle.Builder;
import com.futuredyme.Data.Registry.LessonCycles;
import com.futuredyme.Data.Registry.SubjectConcurrency;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;

import java.sql.Time;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class RandomLessonCycles {
    public static List<LessonCycle> generateViaTokenAuction(TimetableQuery queryEngine, int howManyToRun, LessonCycles cyclesRegistry) {
        List<LessonCycle> allGeneratedCycles = new ArrayList<>();
        List<Buyer<LessonTime>> buyerList = new ArrayList<>();
        PascalsAuctionHouse<LessonTime> pascalsAuctionHouse = new PascalsAuctionHouse<>();
        List<LessonTime> doublePeriodLessonTimes = new ArrayList<>(queryEngine.getLessons(2).toList());
        RandomCourses randomCourses = new RandomCourses();

        for (int i = 0; i < howManyToRun; i++) {
            System.out.println("Auction " + i);

            List<Course> randomList = randomCourses.getRandomCourses(4, 60);

            List<Builder> cycleBuilderList = randomList.stream().map(course -> new Builder(course, cyclesRegistry, queryEngine))
                    .map(builder1 -> builder1.setCapacity(28))
                    .peek(buyerList::add)
                    .toList();

            // Attempt to distribute the lesson cycles non-competitively.
            Set<TimetablePeriod> idealPeriodSet = new HashSet<>();
            for (Builder cycleBuilder: cycleBuilderList
                 ) {
                int loopCounter = 0;
                int loopLimit = queryEngine.getAllPeriods().size();
                while (idealPeriodSet.contains(cycleBuilder.getIdealPeriod()) && loopCounter < loopLimit) {
                    cycleBuilder.rotateSeed(1);
                    loopCounter++;
                }
                idealPeriodSet.add(cycleBuilder.getIdealPeriod());
            }


//        Allocate spreads first.
            long totalSpreadsNeeded = cycleBuilderList.stream().map(builder -> builder.getRemainingTokens().stream().filter(token -> token>1)).count();

            ArrayList<TokenEntryAuction<LessonTime>> tokenEntryAuctions = pascalsAuctionHouse.holdAuctionSeries(doublePeriodLessonTimes, buyerList, 2);

//        Allocate singles next.
            Set<TimetablePeriod> allocatedPeriods = cycleBuilderList.stream()
                    .flatMap(builder -> builder.getAllocatedPeriods().stream())
                    .collect(Collectors.toSet());

            List<LessonTime> remainingLessonTimes = queryEngine.getAvailablePeriods(allocatedPeriods).map(LessonTime::new).toList();

            ArrayList<TokenEntryAuction<LessonTime>> singlesTokenEntryAuctionList = pascalsAuctionHouse.holdAuctionSeries(remainingLessonTimes, buyerList, 1);

//            System.out.println("Number of auctions needed to complete singles allocation: " + singlesTokenEntryAuctionList.size());

            List<LessonCycle> finishedCycleList = cycleBuilderList.stream().map(Builder::build).toList();
            finishedCycleList.forEach(lessonCycle -> {
                allGeneratedCycles.add(lessonCycle);
                cyclesRegistry.add(lessonCycle);
//                System.out.println(lessonCycle);
//                lessonCycle.getAllLessons().forEach(System.out::println);
//                System.out.println("----");
            });
        }
        return allGeneratedCycles;
    }
}
