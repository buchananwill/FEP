package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.LessonCycle;
import com.futuredyme.Data.EducationScheduling.LevelCycleBox;
import com.futuredyme.Data.Registry.LessonCycles;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Development.Benchmark;
import com.futuredyme.Sandbox.*;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        Timetable juddTimetableConstants = JuddTimetableConstants.buildTimetable();
        LessonCycles cycleRegistry = new LessonCycles();
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        JuddFixedCycles juddFixedCycles = new JuddFixedCycles(juddCourses, juddTimetableConstants, cycleRegistry);

        SpecificSchoolBuilder juddBuilder = new SpecificSchoolBuilder(juddTimetableConstants, cycleRegistry, juddCourses, juddFixedCycles);
        Set<LessonCycle> allCycles = new HashSet<>();
        Map<LevelCycleBox, Set<LessonCycle.Factory>> boxBuilderMap = new HashMap<>();

        for (int i = 0; i < 100; i++) {

            LevelCycleBox box = juddBuilder.getLevelCycleBox(YearGroup.YEAR_7);
            Set<LessonCycle.Factory> factories = juddBuilder.initialiseObligatoryBuilders(YearGroup.YEAR_7, box);
            boxBuilderMap.put(box, factories);

        }

        List<LevelCycleBox> boxList = boxBuilderMap.keySet().stream().toList();

        boxBuilderMap.keySet().forEach(levelCycleBox -> {
            juddBuilder.addTokenAuctionsToQueue(boxBuilderMap.get(levelCycleBox), levelCycleBox, 1);
        });

        boxBuilderMap.keySet().forEach(levelCycleBox -> {
            juddBuilder.addTokenAuctionsToQueue(boxBuilderMap.get(levelCycleBox), levelCycleBox, 2);
        });

        juddBuilder.callAuctions();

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

        Benchmark.bencharkAllocatedCycleEfficiency(new TimetableQuery(juddTimetableConstants), cycleRegistry);




        /** 1. Create LevelCycleBoxes for each year group.
         *  2. Years 7 & 8 have no options.
         *  3. Years 9-11 have 4 options, plus obligatory courses.
         *  4. Years 12-13 have 4 options, plus 2 obligatory courses in Year 12 and 1 in year 13.
         *
         **/






    }

}