package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.Process.TaskExtractor;
import com.futuredyme.Data.HungarianAuction.Elements.TaskPool;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Sandbox.SubjectName;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    @NotNull
    static TaskPool<CycleFactory> getTaskPool(List<? extends CycleFactory> cycleFactoryList) {
        TaskExtractor<CycleFactory> factoryTaskExtractor = new TaskExtractor<>();

        return new TaskPool<>(cycleFactoryList.stream()
                .map(factoryTaskExtractor::getAllTasksFromSource)
                .flatMap(List::stream)
                .toList());
    }

    @NotNull
    static List<CycleFactory> getRepresentativeFactoryList(List<SubjectName> intersectingSubjectList, Map<String, List<CycleFactory>> intersectingSubjectFactoryMap) {
        return intersectingSubjectList.stream()
                .map(SubjectName::toString)
                .map(intersectingSubjectFactoryMap::get)
                .map(List::stream)
                .map(Stream::findFirst)
                .map(Optional::orElseThrow)
                .toList();
    }

    static void addFactoriesToSubjectLists(Map<String, List<CycleFactory>> intersectingSubjectFactoryMap, List<CycleFactory> intersectingFactories) {
        intersectingFactories.forEach(cycleFactory -> {
            String subjectName = cycleFactory.getSubjectName();
            intersectingSubjectFactoryMap.computeIfAbsent(subjectName, k -> new ArrayList<>()).add(cycleFactory);
        });
    }

    public static Set<CycleFactory> filterFactoriesBySubjectList(List<SubjectName> subjectList, List<CycleFactory> factories) {
        // Look for the listed subjects and separate out from the other factories.

        Set<String> subjectNameSet = subjectList.stream().map(SubjectName::toString).collect(Collectors.toSet());

        return factories.stream()
                .filter(cycleFactory ->
                        subjectNameSet.contains(cycleFactory.getSubjectName()))
                .collect(Collectors.toSet());
    }

    public static void buildCyclesAndPutIntoBoxes(@NotNull Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxCycleFactoryMap) {
        List<TessellationBox<TimetablePeriod>> boxes = boxCycleFactoryMap.keySet().stream().toList();
        for (TessellationBox<TimetablePeriod> box : boxes) {
            List<CycleFactory> cycleFactories = boxCycleFactoryMap.get(box);
            for (CycleFactory cycleFactory : cycleFactories) {
                LessonCycle builtCycle = cycleFactory.build();
                if (!box.add(builtCycle)) throw new IllegalStateException("Cycle not fitting box!!");
            }
        }
    }

    @NotNull
    public static Map<TessellationBox<TimetablePeriod>, TaskPool<CycleFactory>> getTessellationBoxTaskPoolMap(
            @NotNull Map<TessellationBox<TimetablePeriod>, List<? extends CycleFactory>> boxCycleFactoryMap) {
        Map<TessellationBox<TimetablePeriod>, TaskPool<CycleFactory>> boxTaskPoolMap = new HashMap<>();
        List<TessellationBox<TimetablePeriod>> yearGroupBoxes = boxCycleFactoryMap.keySet().stream().toList();

        yearGroupBoxes
                .forEach(levelCycleBox -> {
            List<CycleFactory> nonIntersectingCycleFactories = new ArrayList<>(boxCycleFactoryMap.get(levelCycleBox));
            @NotNull TaskPool<CycleFactory> cycleFactoryTaskPool = getTaskPool(nonIntersectingCycleFactories);

            boxTaskPoolMap.put(levelCycleBox, cycleFactoryTaskPool);
        });
        return boxTaskPoolMap;
    }

    // TODO Remove this method and replace it with better code to determine the number of teachers required for a cycle.
    public static void incrementCourseTeacherRequirements(List<LessonCycle> lessonCycleList) {
        lessonCycleList.stream()
                .map(LessonCycle::getCourse)
                .forEach(course -> {
                    float teachersNowRequired = course.getStudentToTeacherRatio() + 1;
                    course.setStudentToTeacherRatio(teachersNowRequired);
                });
    }

    private static Set<Set<String>> generateNextCombinationSubset(Deque<String> recursedQueue, Set<String> partialCombination, int numberOfChoicesNeeded) {

        Set<Set<String>> setToReturn = new HashSet<>();
        Deque<String> queueToModify = new ArrayDeque<>(recursedQueue);

        if (numberOfChoicesNeeded - partialCombination.size() == 1) {
            while (!queueToModify.isEmpty()) {
                Set<String> nextSet = new HashSet<>(partialCombination);
                nextSet.add(queueToModify.poll());
                setToReturn.add(nextSet);
            }
        } else {
            while (!queueToModify.isEmpty()) {
                String nextElective = queueToModify.poll();
                Set<String> expandedPartialCombination = new HashSet<>(partialCombination);
                expandedPartialCombination.add(nextElective);
                setToReturn.addAll(generateNextCombinationSubset(queueToModify, expandedPartialCombination, numberOfChoicesNeeded));
            }
        }
        return setToReturn;
    }

    public static Set<Set<String>> generateCombinatorialViaRecursion(Deque<String> electiveQueue, int combinatorialSize) {
        Set<Set<String>> setOfCombinations = new HashSet<>();

        while (!electiveQueue.isEmpty()) {
            String principleElective = electiveQueue.poll();
            Deque<String> queueToRecurse = new ArrayDeque<>(electiveQueue);
            Set<String> partialCombination = new HashSet<>();
            partialCombination.add(principleElective);
            Set<Set<String>> sets = generateNextCombinationSubset(queueToRecurse, partialCombination, combinatorialSize);
            setOfCombinations.addAll(sets);
        }
        return setOfCombinations;
    }
}
