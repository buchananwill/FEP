package com.futuredyme;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;

import com.futuredyme.Data.HungarianAuction.TaskOffering;
import com.futuredyme.Data.HungarianAuction.TaskExtractor;
import com.futuredyme.Data.HungarianAuction.TaskPool;
import com.futuredyme.Data.HungarianAuction.TaskSource;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycles;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Development.Benchmark;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.GUI.Frames.GUITest;
import com.futuredyme.Sandbox.*;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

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
        int numberOfAllocations = 200;
        Set<TaskOffering<CycleFactory>> taskOfferings = new HashSet<>();
        TaskExtractor<CycleFactory> factoryTaskExtractor = new TaskExtractor<>();

        for (int i = 0; i < numberOfAllocations; i++) {

            LessonCycleBox<Person> box = juddBuilder.getLessonCycleBox(YearGroup.YEAR_7);
            Set<CycleFactory> factories = juddBuilder.initialiseObligatoryBuilders(YearGroup.YEAR_7, box);
            boxBuilderMap.put(box, factories);

        }

        List<LessonCycleBox<Person>> boxList = boxBuilderMap.keySet().stream().toList();

        Map<LessonCycleBox<Person>, TaskPool<CycleFactory>> boxTaskPoolMap = new HashMap<>();

        boxList.forEach(levelCycleBox -> {
            Set<CycleFactory> cycleFactories = boxBuilderMap.get(levelCycleBox);
            Set<TaskOffering<CycleFactory>> taskOfferingList = cycleFactories
                    .stream()
                    .flatMap(
                            (TaskSource<CycleFactory> source) ->
                                    factoryTaskExtractor.getAllTasksFromSource(source).stream())
                    .collect(Collectors.toSet());
            TaskPool<CycleFactory> cycleFactoryTaskPool = new TaskPool<>(taskOfferingList);
            boxTaskPoolMap.put(levelCycleBox, cycleFactoryTaskPool);
        });

        SubjectName maths = SubjectName.MATHS;



        /* START OF ALLOCATION TEST CODE */

        boxList.forEach(levelCycleBox -> {
            juddBuilder.addAllocationsToQueue(levelCycleBox, boxTaskPoolMap.get(levelCycleBox));
        });
            juddBuilder.callAuctions();

        int boxCounter = 0;

        for (LessonCycleBox<Person> box : boxList) {

            int cycleCounter = 0;
            boxCounter++;
            Set<CycleFactory> cycleFactories = boxBuilderMap.get(box);
            for (CycleFactory cycleFactory : cycleFactories) {
                LessonCycle builtCycle = cycleFactory.build();
                if (!box.add(builtCycle)) throw new IllegalStateException("Cycle not fitting box!!");
                cycleCounter++;
            }
        }



//        GUITest GUITestFrame = new GUITest(juddTimetableConstants, boxList);


        Benchmark.bencharkAllocatedCycleEfficiency(new TimetableQuery(juddTimetableConstants), cycleRegistry);



        /** TODO:
         *  1. Create LessonCycleBox<Student> for each year group.
         *  2. Years 7 & 8 have no options.
         *  3. Years 9-11 have 4 options, plus obligatory courses.
         *  4. Years 12-13 have 4 options, plus 2 obligatory courses in Year 12 and 1 in year 13.
         *
         **/






    }

}