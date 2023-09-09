package com.futuredyme.Utils;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public class RecursiveCombinatorialGenerator<T> {
    private Set<Set<T>> generateNextCombinationSubset(Deque<T> recursedQueue, Set<T> partialCombination, int numberOfChoicesNeeded) {

        Set<Set<T>> setToReturn = new HashSet<>();
        Deque<T> queueToModify = new ArrayDeque<>(recursedQueue);

        if (numberOfChoicesNeeded - partialCombination.size() == 1) {
            while (!queueToModify.isEmpty()) {
                Set<T> nextSet = new HashSet<>(partialCombination);
                nextSet.add(queueToModify.poll());
                setToReturn.add(nextSet);
            }
        } else {
            while (!queueToModify.isEmpty()) {
                T nextElective = queueToModify.poll();
                Set<T> expandedPartialCombination = new HashSet<>(partialCombination);
                expandedPartialCombination.add(nextElective);
                setToReturn.addAll(generateNextCombinationSubset(queueToModify, expandedPartialCombination, numberOfChoicesNeeded));
            }
        }
        return setToReturn;
    }

    public Set<Set<T>> generateCombinatorialViaRecursion(Deque<T> electiveQueue, int combinatorialSize) {
        Set<Set<T>> setOfCombinations = new HashSet<>();

        while (!electiveQueue.isEmpty()) {
            T principleElective = electiveQueue.poll();
            Deque<T> queueToRecurse = new ArrayDeque<>(electiveQueue);
            Set<T> partialCombination = new HashSet<>();
            partialCombination.add(principleElective);
            if (combinatorialSize==1) setOfCombinations.add(partialCombination);
            else {
                Set<Set<T>> sets = generateNextCombinationSubset(queueToRecurse, partialCombination, combinatorialSize);
                setOfCombinations.addAll(sets);
            }
        }
        return setOfCombinations;
    }
}
