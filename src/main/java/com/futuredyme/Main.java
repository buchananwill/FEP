package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;

import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycles;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Development.Benchmark;
import com.futuredyme.GUI.Frames.GUITest;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        UISetup.initLAF();
        Timetable juddTimetableConstants = JuddTimetableConstants.buildTimetable();
        LessonCycles cycleRegistry = new LessonCycles();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddTimetableConstants, cycleRegistry);

        SpecificSchoolBuilder juddBuilder = new SpecificSchoolBuilder(juddTimetableConstants, cycleRegistry, juddCourses, juddFixedCycles);
        Set<LessonCycle> allCycles = new HashSet<>();
        Map<LessonCycleBox<Person>, Set<CycleFactory>> boxBuilderMap = new HashMap<>();
        int numberOfAllocations = 6;

        for (int i = 0; i < numberOfAllocations; i++) {

            LessonCycleBox<Person> box = juddBuilder.getLessonCycleBox(YearGroup.YEAR_7);
            Set<CycleFactory> factories = juddBuilder.initialiseObligatoryBuilders(YearGroup.YEAR_7, box);
            boxBuilderMap.put(box, factories);

        }

        List<LessonCycleBox<Person>> boxList = boxBuilderMap.keySet().stream().toList();

        boxBuilderMap.keySet().forEach(levelCycleBox -> {
            juddBuilder.addTokenAuctionsToQueue(boxBuilderMap.get(levelCycleBox), levelCycleBox, 1);
        });

        boxBuilderMap.keySet().forEach(levelCycleBox -> {
            juddBuilder.addTokenAuctionsToQueue(boxBuilderMap.get(levelCycleBox), levelCycleBox, 2);
        });
        LocalTime before = LocalTime.now();
        juddBuilder.callAuctions();
        LocalTime after = LocalTime.now();
        Duration between = Duration.between(before, after);
        System.out.println("Time taken for " + numberOfAllocations + " allocations: " + between.toMillis());

        int boxCounter = 0;

        for (LessonCycleBox<Person> box : boxList) {
            System.out.println("Box Counter: " + boxCounter);
            int cycleCounter = 0;
            boxCounter++;
            Set<CycleFactory> cycleFactories = boxBuilderMap.get(box);
            for (CycleFactory cycleFactory : cycleFactories) {
                LessonCycle builtCycle = cycleFactory.build();
                System.out.println(builtCycle);
                if (!box.add(builtCycle)) throw new IllegalStateException("Cycle not fitting box!!");
                System.out.println("Cycle Counter: " + cycleCounter);
                cycleCounter++;
            }
            System.out.println("Box filled! \n -------- \n" );
        }

//        boolean moreDoubles = true;
//        while (moreDoubles) {
//            moreDoubles = builders.stream().anyMatch(builder -> builder.hasTokensOfSize(2));
//            juddBuilder.addTokenAuctionsToQueue(builders, box, 2);
//        }
//
//        boolean moreSingles = true;
//        while (moreSingles) {
//            moreSingles = builders.stream().anyMatch(builder -> builder.hasTokensOfSize(1));
//            juddBuilder.addTokenAuctionsToQueue(builders, box, 1);
//        }
//            Set<LessonCycle> lessonCycleSet = builders.stream().map(LessonCycle.Builder::build).collect(Collectors.toSet());
//            allCycles.addAll(lessonCycleSet);

        GUITest GUITestFrame = new GUITest(juddTimetableConstants, boxList);


//        Benchmark.bencharkAllocatedCycleEfficiency(new TimetableQuery(juddTimetableConstants), cycleRegistry);




        /** 1. Create LessonCycleBox<Student> for each year group.
         *  2. Years 7 & 8 have no options.
         *  3. Years 9-11 have 4 options, plus obligatory courses.
         *  4. Years 12-13 have 4 options, plus 2 obligatory courses in Year 12 and 1 in year 13.
         *
         **/






    }

}