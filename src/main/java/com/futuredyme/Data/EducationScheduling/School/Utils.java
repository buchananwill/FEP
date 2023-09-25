package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Data.HungarianAuction.Elements.TaskPool;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Sandbox.SubjectName;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {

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
