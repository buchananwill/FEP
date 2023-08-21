package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Boxes.IntersectedCycleBoxSet;
import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.TaskExtractor;
import com.futuredyme.Data.HungarianAuction.TaskOffering;
import com.futuredyme.Data.HungarianAuction.TaskPool;
import com.futuredyme.Data.HungarianAuction.TaskSource;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Sandbox.SubjectName;
import com.futuredyme.Sandbox.YearGroup;

import java.util.*;
import java.util.stream.Collectors;

public class SchoolFactory {
    private final SchoolBuilder builder;

    public List<TessellationBox<TimetablePeriod>> getAllBoxes() {
        return allBoxes;
    }

    private final List<TessellationBox<TimetablePeriod>> allBoxes = new ArrayList<>();

    public SchoolFactory(SchoolBuilder builder) {
        this.builder = builder;
    }
    
    public void buildSchool(int numberOfAllocations, YearGroup testYearGroup, SubjectName anIntersectingSubject) {
        TaskExtractor<CycleFactory> factoryTaskExtractor = new TaskExtractor<>();


        // Data for non-intersecting boxes
        Map<TessellationBox<TimetablePeriod>, Set<CycleFactory>> boxBuilderMap = new HashMap<>();


        // Data for intersection boxes
        List<CycleFactory> intersectingFactories = new ArrayList<>();
        IntersectedCycleBoxSet<Person> intersectedCycleBoxSet = new IntersectedCycleBoxSet<>();


        for (int i = 0; i < numberOfAllocations; i++) {

            // Make a new cycle box (comes with fixed cycles in place)
            LessonCycleBox<Person> box = builder.getLessonCycleBox(testYearGroup);

            // Get the obligatory factories
            Set<CycleFactory> factories = builder.initialiseObligatoryBuilders(testYearGroup, box);

            // Store for later reference
            boxBuilderMap.put(box, factories);
            allBoxes.add(box);

            // Align all boxes in this allocation (which is an entire year group at the moment).
            intersectedCycleBoxSet.alignBox(box);

            // Look for the intersected subject and separate out from the other factories.
            int numberOfFactories = factories.size();
            ArrayList<CycleFactory> factoryArrayList = new ArrayList<>(factories);
            for (int facIndex = 0; facIndex < numberOfFactories; facIndex++) {
                CycleFactory cycleFactory = factoryArrayList.get(facIndex);
                if (cycleFactory.getSubjectName().equals(anIntersectingSubject.toString())) {
                    cycleFactory.setBoxToConstrainCycle(intersectedCycleBoxSet);
                    factories.remove(cycleFactory);
                    intersectingFactories.add(cycleFactory);
                    break;
                }

            }
        }


        // Create the intersecting task pool.
        CycleFactory representativeIntersectingFactory = intersectingFactories.get(0);
        List<TaskOffering<CycleFactory>> intersectingAllocationTasks = factoryTaskExtractor.getAllTasksFromSource(representativeIntersectingFactory);
        TaskPool<CycleFactory> intersectedTaskPool = new TaskPool<>(intersectingAllocationTasks);

        // Create the non-intersecting task pools.
        Map<TessellationBox<TimetablePeriod>, TaskPool<CycleFactory>> boxTaskPoolMap = new HashMap<>();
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


        /* START OF ALLOCATION PROCESS TEST CODE */

        // Do the intersected cycles first.
        builder.addAllocationsToQueue(intersectedCycleBoxSet, intersectedTaskPool);
        builder.callAuctions();

        // Add them to the boxes.
        LessonCycle mathsCycle = representativeIntersectingFactory.build();
        intersectedCycleBoxSet.add(mathsCycle);

        // Then do the non-intersecting cycles.
        allBoxes.forEach(levelCycleBox -> {
            builder.addAllocationsToQueue(levelCycleBox, boxTaskPoolMap.get(levelCycleBox));
        });
        builder.callAuctions();

        int boxCounter = 0;

        // Build all the complete cycles and put them in the boxes.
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


        /* END OF THE ALLOCATION TEST CODE */
    }




}
