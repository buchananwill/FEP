package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.TaskExtractor;
import com.futuredyme.Data.HungarianAuction.TaskOffering;
import com.futuredyme.Data.HungarianAuction.TaskPool;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Sandbox.SubjectName;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    @NotNull
    static List<TaskOffering<CycleFactory>> getTaskOfferingList(List<CycleFactory> cycleFactoryList) {
        TaskExtractor<CycleFactory> factoryTaskExtractor = new TaskExtractor<>();

        return cycleFactoryList.stream()
                .map(factoryTaskExtractor::getAllTasksFromSource)
                .flatMap(List::stream)
                .toList();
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
            @NotNull Map<TessellationBox<TimetablePeriod>, List<CycleFactory>> boxCycleFactoryMap) {
        Map<TessellationBox<TimetablePeriod>, TaskPool<CycleFactory>> boxTaskPoolMap = new HashMap<>();
        List<TessellationBox<TimetablePeriod>> yearGroupBoxes = boxCycleFactoryMap.keySet().stream().toList();

        yearGroupBoxes
                .forEach(levelCycleBox -> {
            List<CycleFactory> nonIntersectingCycleFactories = new ArrayList<>(boxCycleFactoryMap.get(levelCycleBox));
            List<TaskOffering<CycleFactory>> taskOfferingList = getTaskOfferingList(nonIntersectingCycleFactories);
            TaskPool<CycleFactory> cycleFactoryTaskPool = new TaskPool<>(taskOfferingList);
            boxTaskPoolMap.put(levelCycleBox, cycleFactoryTaskPool);
        });
        return boxTaskPoolMap;
    }

    // TODO Remove this method and replace it with better code to determine the number of teachers required for a cycle.
    public static void incrementCourseTeacherRequirements(List<LessonCycle> lessonCycleList) {
        lessonCycleList.stream()
                .map(LessonCycle::getCourse)
                .forEach(course -> {
                    int teachersNowRequired = course.getTeachersRequiredPerCycle() + 1;
                    course.setTeachersRequiredPerCycle(teachersNowRequired);
                });
    }
}
