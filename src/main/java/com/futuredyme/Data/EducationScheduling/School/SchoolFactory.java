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
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SchoolFactory {
    private final SchoolBuilder builder;

    public List<TessellationBox<TimetablePeriod>> getAllBoxes() {
        return allBoxes;
    }

    private final List<TessellationBox<TimetablePeriod>> allBoxes = new ArrayList<>();

    public SchoolFactory(SchoolBuilder builder) {
        this.builder = builder;
    }
    
    public void buildYearGroup(int numberOfAllocations, YearGroup yearGroup, List<SubjectName> intersectingSubjectList) {
        ArrayList<LessonCycleBox<Person>> yearGroupBoxes = new ArrayList<>();


        // Data maps
        Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap = new HashMap<>();
        IntersectedCycleBoxSet<Person> intersectedCycleBoxSet = new IntersectedCycleBoxSet<>();
        Map<String, List<CycleFactory>> intersectingSubjectFactoryMap = new HashMap<>();



        // Initialise the cycles and boxes for allocation.
        for (int i = 0; i < numberOfAllocations; i++) {

            // Make a new cycle box (comes with fixed cycles in place)
            LessonCycleBox<Person> box = builder.getLessonCycleBox(yearGroup);

            // Get the obligatory factories
            Set<CycleFactory> obligatoryFactories = builder.initialiseObligatoryFactories(yearGroup, box);


            // Sorting the intersecting factories from the standard ones.
            Set<CycleFactory> intersectingFactories = filterFactoriesBySubjectList(intersectingSubjectList, obligatoryFactories);
            addFactoriesToSubjectLists(intersectingSubjectFactoryMap, intersectingFactories);
            
            // Align all boxes in this allocation (which is an entire year group at the moment).
            intersectedCycleBoxSet.alignBox(box);
            intersectingFactories.forEach(cycleFactory -> cycleFactory.setBoxToConstrainCycle(intersectedCycleBoxSet));


            // Store the non-intersecting factories for later reference
            List<CycleFactory> normalFactories = obligatoryFactories.stream()
                    .filter(cycleFactory -> !intersectingFactories.contains(cycleFactory))
                    .toList();
            boxBuilderMap.put(box, normalFactories);
            yearGroupBoxes.add(box);
            allBoxes.add(box);
        }
        

        // Create the intersecting task pool.

        List<CycleFactory> representativeFactoryList = getRepresentativeFactoryList(intersectingSubjectList, intersectingSubjectFactoryMap);

        List<TaskOffering<CycleFactory>> intersectedTaskOfferingList = getTaskOfferingList(representativeFactoryList);

        TaskPool<CycleFactory> intersectedTaskPool = new TaskPool<>(intersectedTaskOfferingList);

        // Create the non-intersecting task pools.
        Map<TessellationBox<TimetablePeriod>, TaskPool<CycleFactory>> boxTaskPoolMap = getTessellationBoxTaskPoolMap(boxBuilderMap);


        /* START OF ALLOCATION PROCESS TEST CODE */

        // Do the intersected cycles first.
        builder.addAllocationsToQueue(intersectedCycleBoxSet, intersectedTaskPool);
        builder.callAuctions();

        // Add the intersectedCycles to the boxes.
        representativeFactoryList.stream()
                        .map(CycleFactory::build)
                                .forEach(intersectedCycleBoxSet::add);
        

        // Then do the non-intersecting cycles.
        yearGroupBoxes.forEach(levelCycleBox -> {
            builder.addAllocationsToQueue(levelCycleBox, boxTaskPoolMap.get(levelCycleBox));
        });
        builder.callAuctions();


        // Build all the complete cycles and put them in the boxes.
        buildCyclesAndPutIntoBoxes(boxBuilderMap);


        /* END OF THE ALLOCATION TEST CODE */
    }

    @NotNull
    private Map<TessellationBox<TimetablePeriod>, TaskPool<CycleFactory>> getTessellationBoxTaskPoolMap(
            Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap) {
        Map<TessellationBox<TimetablePeriod>, TaskPool<CycleFactory>> boxTaskPoolMap = new HashMap<>();
        List<TessellationBox<TimetablePeriod>> yearGroupBoxes = boxBuilderMap.keySet().stream().toList();

        yearGroupBoxes
                .forEach(levelCycleBox -> {
            List<CycleFactory> nonIntersectingCycleFactories = new ArrayList<>(boxBuilderMap.get(levelCycleBox));
            List<TaskOffering<CycleFactory>> taskOfferingList = getTaskOfferingList(nonIntersectingCycleFactories);
            TaskPool<CycleFactory> cycleFactoryTaskPool = new TaskPool<>(taskOfferingList);
            boxTaskPoolMap.put(levelCycleBox, cycleFactoryTaskPool);
        });
        return boxTaskPoolMap;
    }

    @NotNull
    private static List<TaskOffering<CycleFactory>> getTaskOfferingList(List<CycleFactory> cycleFactoryList) {
        TaskExtractor<CycleFactory> factoryTaskExtractor = new TaskExtractor<>();

        return cycleFactoryList.stream()
                .map(factoryTaskExtractor::getAllTasksFromSource)
                .flatMap(List::stream)
                .toList();
    }

    private void buildCyclesAndPutIntoBoxes(Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxBuilderMap) {
        List<TessellationBox<TimetablePeriod>> boxes = boxBuilderMap.keySet().stream().toList();
        for (TessellationBox<TimetablePeriod> box : boxes) {
            List<CycleFactory> cycleFactories = boxBuilderMap.get(box);
            for (CycleFactory cycleFactory : cycleFactories) {
                LessonCycle builtCycle = cycleFactory.build();
                if (!box.add(builtCycle)) throw new IllegalStateException("Cycle not fitting box!!");
            }
        }
    }

    @NotNull
    private static List<CycleFactory> getRepresentativeFactoryList(List<SubjectName> intersectingSubjectList, Map<String, List<CycleFactory>> intersectingSubjectFactoryMap) {
        return intersectingSubjectList.stream()
                .map(SubjectName::toString)
                .map(intersectingSubjectFactoryMap::get)
                .map(List::stream)
                .map(Stream::findFirst)
                .map(Optional::orElseThrow)
                .toList();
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
    }
    



}
