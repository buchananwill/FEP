package com.futuredyme;

import com.futuredyme.Data.EducationScheduling.Boxes.IntersectedCycleBoxSet;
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
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Development.Benchmark;
import com.futuredyme.GUI.Frames.GUITest;
import com.futuredyme.GUI.UISetup;
import com.futuredyme.Sandbox.*;
import com.futuredyme.Utils.CartesianProduct;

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
        Map<TessellationBox<TimetablePeriod>, Set<CycleFactory>> boxBuilderMap = new HashMap<>();
        int numberOfAllocations = 200;
        Set<TaskOffering<CycleFactory>> taskOfferings = new HashSet<>();
        TaskExtractor<CycleFactory> factoryTaskExtractor = new TaskExtractor<>();
        Set<CycleFactory> nonMathsFactories = new HashSet<>();
        List<CycleFactory> mathsFactories = new ArrayList<>();
        List<TessellationBox<TimetablePeriod>> allBoxes = new ArrayList<>();
        IntersectedCycleBoxSet<Person> intersectedCycleBoxSet = new IntersectedCycleBoxSet<>();

        SubjectName maths = SubjectName.MATHS;

        for (int i = 0; i < numberOfAllocations; i++) {

            LessonCycleBox<Person> box = juddBuilder.getLessonCycleBox(YearGroup.YEAR_7);
            Set<CycleFactory> factories = juddBuilder.initialiseObligatoryBuilders(YearGroup.YEAR_7, box);
            boxBuilderMap.put(box, factories);
            allBoxes.add(box);
            intersectedCycleBoxSet.alignBox(box);
            int numberOfFactories = factories.size();
            ArrayList<CycleFactory> factoryArrayList = new ArrayList<>(factories);
            for (int facIndex = 0; facIndex < numberOfFactories; facIndex++) {
                CycleFactory cycleFactory = factoryArrayList.get(facIndex);
                if (cycleFactory.getSubjectName().equals(maths.toString())) {
                    cycleFactory.setBoxToConstrainCycle(intersectedCycleBoxSet);
                    factories.remove(cycleFactory);
                    mathsFactories.add(cycleFactory);
                    break;
                }
            nonMathsFactories.addAll(factories);
            }
        }





        Map<TessellationBox<TimetablePeriod>, TaskPool<CycleFactory>> boxTaskPoolMap = new HashMap<>();

        CycleFactory mathsFactory1 = mathsFactories.get(0);
        List<TaskOffering<CycleFactory>> mathsTasks = factoryTaskExtractor.getAllTasksFromSource(mathsFactory1);
        TaskPool<CycleFactory> mathsFactoryTaskPool = new TaskPool<>(mathsTasks);

        allBoxes.forEach(levelCycleBox -> {
            Set<CycleFactory> nonMathsCycleFactories = boxBuilderMap.get(levelCycleBox);
            Set<TaskOffering<CycleFactory>> taskOfferingSet = nonMathsCycleFactories
                    .stream()
                    .flatMap(
                            (TaskSource<CycleFactory> source) ->
                                    factoryTaskExtractor.getAllTasksFromSource(source).stream())
                    .collect(Collectors.toSet());
            TaskPool<CycleFactory> cycleFactoryTaskPool = new TaskPool<>(taskOfferingSet);
            boxTaskPoolMap.put(levelCycleBox, cycleFactoryTaskPool);
        });


        TimetableQuery timetableQuery = new TimetableQuery(juddTimetableConstants);
        List<TimetablePeriod> list1 = timetableQuery.getAllPeriods().stream().toList();
        List<TimetablePeriod> list2 = timetableQuery.getAllPeriods().stream().toList();

        CartesianProduct<TimetablePeriod> timetablePeriodCartesianProduct = new CartesianProduct<>(List.of(list1, list2));

        double value = 27.75;
        double negativeNormalised = TimetableQuery.normalisePhaseDelta(-value);
        double positiveNormalised = TimetableQuery.normalisePhaseDelta(value);




        /* START OF ALLOCATION TEST CODE */

        juddBuilder.addAllocationsToQueue(intersectedCycleBoxSet, mathsFactoryTaskPool);
        juddBuilder.callAuctions();
        LessonCycle mathsCycle = mathsFactory1.build();
        intersectedCycleBoxSet.add(mathsCycle);

        allBoxes.forEach(levelCycleBox -> {
            juddBuilder.addAllocationsToQueue(levelCycleBox, boxTaskPoolMap.get(levelCycleBox));
        });
            juddBuilder.callAuctions();

        int boxCounter = 0;

        for (TessellationBox<TimetablePeriod> box : allBoxes) {
            if (box.equals(intersectedCycleBoxSet)) continue;
            int cycleCounter = 0;
            boxCounter++;
            Set<CycleFactory> cycleFactories = boxBuilderMap.get(box);
            for (CycleFactory cycleFactory : cycleFactories) {
                LessonCycle builtCycle = cycleFactory.build();
                if (!box.add(builtCycle)) throw new IllegalStateException("Cycle not fitting box!!");
                cycleCounter++;

            }
        }




        GUITest GUITestFrame = new GUITest(juddTimetableConstants, allBoxes);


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