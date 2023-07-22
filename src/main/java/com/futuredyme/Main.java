package com.futuredyme;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.*;
import com.futuredyme.Data.Registry.LessonCycles;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Sandbox.JuddTimetableConstants;
import com.futuredyme.Sandbox.RandomLessonCycles;
import com.futuredyme.Utils.Collatz;

import java.util.*;
import java.util.function.DoubleToIntFunction;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        Timetable testTimetable = JuddTimetableConstants.buildTimetable();
        TimetableQuery queryEngine = new TimetableQuery(testTimetable);
        LessonCycles cycleRegistry = new LessonCycles();
        Random rand = new Random();




        List<LessonCycle> randomCycles = RandomLessonCycles.generateViaTokenAuction(queryEngine, 1000, cycleRegistry);

///** COMMENTED OUT STUFF STARTS HERE!
        System.out.println("Cycles generated. Beginning tessellation.");

//        var allSets = cycleRegistry.getSubjectCycleSets(60);

        Map<AcademicSubject, Set<LessonCycle>> groupedCycles = randomCycles.stream()
                .collect(Collectors.groupingBy(LessonCycle::getSubject, Collectors.toSet()
                        )
                );

        for (AcademicSubject key:groupedCycles.keySet()
             ) {

            var firstSubjectSet = groupedCycles.get(key);
            System.out.println("Number of periods in these cycles: " + firstSubjectSet.stream().mapToInt(LessonCycle::getNumPeriods).sum());
            Set<CanTessellate<TimetablePeriod>> firstUntessellatedSet = new HashSet<>(firstSubjectSet);
            SubjectBoxTessellator myFirstTessellator = new SubjectBoxTessellator(key, 60, queryEngine);
            System.out.println("Beginning Tessellation");
            if (myFirstTessellator.solve(firstUntessellatedSet)) {
                Set<TessellationBox<TimetablePeriod>> boxTessellatorSet = myFirstTessellator.getTessellatedItems();
                int numBoxes = boxTessellatorSet.size();
                System.out.println("Number of boxes created: " + numBoxes);
                Set<SubjectCycleBox> subjectCycleBoxSet = boxTessellatorSet
                        .stream()
                        .map(timetablePeriodTessellationBox -> (SubjectCycleBox) timetablePeriodTessellationBox)
                        .collect(Collectors.toSet());
                int numOfPeriods = subjectCycleBoxSet.stream().mapToInt(SubjectCycleBox::countPeriods).sum();
                System.out.println("Number of periods in the box set: " + numOfPeriods);
                System.out.println("Ratio periods per box: " + (numOfPeriods/numBoxes));
//                subjectCycleBoxSet.forEach(System.out::println);
                System.out.println(" ");
        }

        }



//        System.out.println(allSets);

//        for (Subject subjectKey:allSets.keySet()
//             ) {
//            if (allSets.get(subjectKey)!=null) {
//                System.out.println(subjectKey.subjectName() + " has " + allSets.get(subjectKey).size() + " sets of cycles.");
//                var cyclesOfSubject =randomCycles.stream().filter(lessonCycle -> lessonCycle.getSubject().equals(subjectKey)).toList();
//                long numOfCycles = cyclesOfSubject.size();
//                System.out.println("Total number of cycles: " +numOfCycles);
//                long numOfPeriods = cyclesOfSubject.stream().map(LessonCycle::getNumPeriods).mapToInt(Integer::intValue).sum();
//                long periodsFromSets = allSets.get(subjectKey).stream().map(LessonCycleSet::countPeriods).mapToInt(Integer::intValue).sum();
//                System.out.println(numOfPeriods);
//                System.out.println(periodsFromSets);
//                System.out.println("No missing periods = " + (numOfPeriods==periodsFromSets) + "\n");
//
//            }
//            else System.out.println("Subject key returned null.");
//        }
//**/ MEGA COMMENT ENDS HERE
    }

}