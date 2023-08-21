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
    
    public void buildYearGroup(int numberOfAllocations, YearGroup yearGroup, SubjectName anIntersectingSubject) {
        TaskExtractor<CycleFactory> factoryTaskExtractor = new TaskExtractor<>();


        // Data map for non-intersecting boxes
        Map<TessellationBox<TimetablePeriod>, Set<CycleFactory>> boxBuilderMap = new HashMap<>();
        IntersectedCycleBoxSet<Person> intersectedCycleBoxSet = new IntersectedCycleBoxSet<>();
        Map<String, List<CycleFactory>> intersectingSubjectFactoryMap = new HashMap<>();



        // Initialise the cycles and boxes for allocation.
        for (int i = 0; i < numberOfAllocations; i++) {

            // Make a new cycle box (comes with fixed cycles in place)
            LessonCycleBox<Person> box = builder.getLessonCycleBox(yearGroup);

            // Get the obligatory factories
            Set<CycleFactory> obligatoryFactories = builder.initialiseObligatoryFactories(yearGroup, box);


            // Align all boxes in this allocation (which is an entire year group at the moment).
            Set<CycleFactory> intersectingFactories = filterFactoriesBySubjectList(List.of(anIntersectingSubject), obligatoryFactories);
            addFactoriesToSubjectLists(intersectingSubjectFactoryMap, intersectingFactories);
            intersectedCycleBoxSet.alignBox(box);

            // Store the non-intersecting factories for later reference
            HashSet<CycleFactory> normalFactories = new HashSet<>(obligatoryFactories);
            normalFactories.removeAll(intersectingFactories);
            boxBuilderMap.put(box, normalFactories);
            allBoxes.add(box);


        }


        // Sorting the intersecting factories from the standard ones.



        // Create the intersecting task pool.
        List<CycleFactory> intersectingFactories = intersectingSubjectFactoryMap.get(anIntersectingSubject.toString());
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

    private static void addFactoriesToSubjectLists(Map<String, List<CycleFactory>> intersectingSubjectFactoryMap, Set<CycleFactory> intersectingFactories) {
        intersectingFactories.forEach(cycleFactory -> {
            String subjectName = cycleFactory.getSubjectName();
            intersectingSubjectFactoryMap.computeIfAbsent(subjectName, k -> new ArrayList<>()).add(cycleFactory);
        });
    }

    private Set<CycleFactory> filterFactoriesBySubjectList(List<SubjectName> subjectList, Set<CycleFactory> factories) {
        // Look for the intersected subjects and separate out from the other factories.

        Set<String> subjectNameSet = subjectList.stream().map(SubjectName::toString).collect(Collectors.toSet());

        return factories.stream()
                .filter(cycleFactory ->
                        subjectNameSet.contains(cycleFactory.getSubjectName()))
                .collect(Collectors.toSet());

        /* Old iterative approach.
        int numberOfFactories = factories.size();
        ArrayList<CycleFactory> factoryArrayList = new ArrayList<>(factories);
        for (int facIndex = 0; facIndex < numberOfFactories; facIndex++) {
            CycleFactory cycleFactory = factoryArrayList.get(facIndex);
            if (cycleFactory.getSubjectName().equals(intersectingSubjectList.toString())) {
                cycleFactory.setBoxToConstrainCycle(intersectedCycleBoxSet);
                factories.remove(cycleFactory);
                intersectingFactories.add(cycleFactory);
                break;
            }

        }
          */
    }


}
