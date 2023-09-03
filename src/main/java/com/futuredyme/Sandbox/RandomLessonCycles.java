//package com.futuredyme.Sandbox;
//
//import com.futuredyme.Data.HungarianAuction.Elements.TaskSource;
//import com.futuredyme.Data.HungarianAuction.Process.TaskAuctionHouse;
//import com.futuredyme.Data.Education.Course;
//import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
//import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle.Factory;
//import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycles;
//import com.futuredyme.Data.Scheduling.LessonTime;
//import com.futuredyme.Data.Scheduling.TimetablePeriod;
//import com.futuredyme.Data.Scheduling.TimetableQuery;
//
//import java.util.ArrayList;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//public class RandomLessonCycles {
//    public static List<LessonCycle> generateViaTokenAuction(TimetableQuery queryEngine, int howManyToRun, LessonCycles cyclesRegistry) {
//        List<LessonCycle> allGeneratedCycles = new ArrayList<>();
//        Set<TaskSource<LessonTime>> taskSourceList = new HashSet<>();
//        TaskAuctionHouse<LessonCycle.Factory> taskAuctionHouse = new TaskAuctionHouse<>();
//        Set<LessonTime> doublePeriodLessonTimes = queryEngine.getLessons(2).collect(Collectors.toSet());
//        RandomCourses randomCourses = new RandomCourses();
//
//        for (int i = 0; i < howManyToRun; i++) {
//            System.out.println("Auction series " + i);
//
//            List<Course> randomList = randomCourses.getRandomCourses(5, 60);
//
//            List<Factory> cycleFactoryList = randomList.stream()
//                    .map(course -> new Factory(course, cyclesRegistry, queryEngine))
//                    .toList();
//
//            taskSourceList.addAll(cycleFactoryList);
//
//            System.out.println("Number of periods needed for these cycles: " + cycleFactoryList.stream().mapToInt(builder -> builder.getRemainingTokens().stream().mapToInt(Integer::intValue).sum()).sum());
//
////            // Attempt to distribute the lesson cycles non-competitively.
////            Set<TimetablePeriod> idealPeriodSet = new HashSet<>();
////            for (Builder cycleBuilder: cycleBuilderList
////                 ) {
////                int loopCounter = 0;
////                int loopLimit = queryEngine.getAllPeriods().size();
////                while (idealPeriodSet.contains(cycleBuilder.getIdealPeriod()) && loopCounter < loopLimit) {
////                    cycleBuilder.rotateSeed(1);
////                    loopCounter++;
////                }
////                idealPeriodSet.add(cycleBuilder.getIdealPeriod());
////            }
//
//
////        Allocate spreads first.
//
//            taskAuctionHouse.openAuctionSeries(doublePeriodLessonTimes, taskSourceList, 2);
//
////        Allocate singles next.
//            Set<TimetablePeriod> allocatedPeriods = cycleFactoryList.stream()
//                    .flatMap(builder -> builder.getAllocatedPeriods().stream())
//                    .collect(Collectors.toSet());
//
//            Set<LessonTime> remainingLessonTimes = queryEngine.getAvailablePeriods(allocatedPeriods).map(LessonTime::new).collect(Collectors.toSet());
//
//            taskAuctionHouse.openAuctionSeries(remainingLessonTimes, taskSourceList, 1);
//
////            System.out.println("Number of auctions needed to complete singles allocation: " + singlesTokenEntryAuctionList.size());
//
//            List<LessonCycle> finishedCycleList = cycleFactoryList.stream().map(Factory::build).toList();
//            finishedCycleList.forEach(lessonCycle -> {
//                allGeneratedCycles.add(lessonCycle);
//                cyclesRegistry.add(lessonCycle);
////                System.out.println(lessonCycle);
////                lessonCycle.getAllLessons().forEach(System.out::println);
////                System.out.println("----");
//            });
//            taskSourceList.clear();
//        }
//        return allGeneratedCycles;
//    }
//}
