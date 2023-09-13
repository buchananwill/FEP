package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Data.HungarianAuction.Elements.RedundantSeeming.TaskPool;
import com.futuredyme.Data.HungarianAuction.Process.TaskSlicer;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Sandbox.SubjectName;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    @NotNull
    public static TaskPool<CycleFactory> getNextTaskPool(List<TaskSource<CycleFactory>> cycleFactoryList) {
        TaskSlicer<CycleFactory> factoryTaskSlicer = new TaskSlicer<>();

//        return new TaskPool<>(cycleFactoryList.stream().map(factoryTaskSlicer::getAllTasksFromSource).flatMap(List::stream).toList());
        return new TaskPool<>(factoryTaskSlicer.sliceNextSetOfTasks(cycleFactoryList));
    }

    @NotNull
    public static List<CycleFactory> getRepresentativeFactoryList(List<SubjectName> intersectingSubjectList, Map<String, List<CycleFactory>> intersectingSubjectFactoryMap) {
        return intersectingSubjectList.stream()
                .map(SubjectName::toString)
                .map(intersectingSubjectFactoryMap::get)
                .map(List::stream)
                .map(Stream::findFirst)
                .map(Optional::orElseThrow)
                .toList();
    }

    public static void addFactoriesToSubjectLists(Map<String, List<CycleFactory>> intersectingSubjectFactoryMap, List<CycleFactory> intersectingFactories) {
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

    public static void buildCyclesAndPutIntoBoxes(@NotNull Map<TessellationBox<CycleFactory>, List<CycleFactory>> boxCycleFactoryMap) {
        List<TessellationBox<CycleFactory>> boxes = boxCycleFactoryMap.keySet().stream().toList();
        for (TessellationBox<CycleFactory> box : boxes) {
            List<CycleFactory> cycleFactories = boxCycleFactoryMap.get(box);
            for (CycleFactory cycleFactory : cycleFactories) {
                LessonCycle builtCycle = cycleFactory.build();
                if (!box.add(builtCycle)) throw new IllegalStateException("Cycle not fitting box!!");
            }
        }
    }

    @NotNull
    public static Map<TessellationBox<Worker<CycleFactory>>, TaskPool<CycleFactory>> getTessellationBoxTaskPoolMap(
            @NotNull Map<TessellationBox<Worker<CycleFactory>>, List<? extends CycleFactory>> boxCycleFactoryMap) {
        Map<TessellationBox<Worker<CycleFactory>>, TaskPool<CycleFactory>> boxTaskPoolMap = new HashMap<>();
        List<TessellationBox<Worker<CycleFactory>>> yearGroupBoxes = boxCycleFactoryMap.keySet().stream().toList();

        yearGroupBoxes
                .forEach(levelCycleBox -> {
            List<CycleFactory> nonIntersectingCycleFactories = new ArrayList<>(boxCycleFactoryMap.get(levelCycleBox));
            @NotNull TaskPool<CycleFactory> cycleFactoryTaskPool = getNextTaskPool(
                    nonIntersectingCycleFactories.stream().map(
                            cycleFactory -> (TaskSource<CycleFactory>) cycleFactory
                    ).toList()
            );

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

    @NotNull
    public static WorkerPool<CycleFactory> getCycleFactoryWorkerPool(TessellationBox<CycleFactory> boxForCycles, TaskPool<CycleFactory> taskPool) {
        Set<Integer> taskSizesSet = taskPool.getTaskSizesSet();

        Set<Worker<CycleFactory>> unMappedWorkers = boxForCycles.getUnMappedWorkersFullHierarchy();

        // Set the WorkerPool one time. Add valid WorkerGroupings as you need them.
        WorkerPool<CycleFactory> workerPool = new WorkerPool<>(unMappedWorkers);

        Set<WorkerGrouping<CycleFactory>> validWorkerGroupings = boxForCycles.getWorkerGroupings().stream()
                .filter(subDomain -> unMappedWorkers.containsAll(subDomain.getWorkerUnits()))
                .filter(subDomain -> taskSizesSet.contains(subDomain.getSize()))
                .map(subDomain -> (LessonTime) subDomain)
                .map(lessonTime -> (WorkerGrouping<CycleFactory>) lessonTime)
                .collect(Collectors.toSet());

        workerPool.addValidWorkerGroupings(validWorkerGroupings);
        return workerPool;
    }
}
