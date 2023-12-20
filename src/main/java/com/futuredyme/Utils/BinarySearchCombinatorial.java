package com.futuredyme.Utils;

import com.futuredyme.Data.HungarianAuction.Method.Assignment;
import com.futuredyme.Data.HungarianAuction.Method.CostMatrixWorkerGroupings;
import com.futuredyme.Development.ReAssignmentManipulations.AssignmentCostLists;
import com.futuredyme.Development.ReAssignmentManipulations.TestTask;
import com.futuredyme.Development.ReAssignmentManipulations.TestWorker;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * NOTE: This implementation skips over the case of choosing no elements.
 */
public class BinarySearchCombinatorial<T> {
    protected final List<T> elements;

    protected final ExhaustiveBinaryCombinatorial combinatorialGenerator;

    public BinarySearchCombinatorial(Set<T> elements) {
        this.elements = List.copyOf(elements);
        combinatorialGenerator = new ExhaustiveBinaryCombinatorial(elements.size());
    }

    // Performing tests!
    public static void main(String[] args) {
        CostMatrixWorkerGroupings<TestTask, TestWorker> testCostMatrix = AssignmentCostLists.getTestCostMatrix();
        AssignmentCostLists.solveMatrix(testCostMatrix);
        Set<Assignment<TestTask, TestWorker>> assignments = testCostMatrix.getAssignments();
        BinarySearchCombinatorial<Assignment<TestTask, TestWorker>> testCombinatorial = new BinarySearchCombinatorial<>(assignments);

        while (testCombinatorial.hasNext()) {
            System.out.println(testCombinatorial.getNext());
        }

    }

    public boolean hasNext() {
        return combinatorialGenerator.hasNext();
    }

    public Set<T> getNext() {
        if (!hasNext()) return new HashSet<>();
        long nextCombinationBinary = combinatorialGenerator.getNext();
        return convertBinaryToSet(nextCombinationBinary);
    }

    @NotNull
    protected Set<T> convertBinaryToSet(long nextCombinationBinary) {
        Set<T> nextCombination = new HashSet<>();
        for (int include = 0; include < elements.size(); include++) {
            if ((nextCombinationBinary & (1 << include)) != 0) nextCombination.add(elements.get(include));
        }
        return nextCombination;
    }

    public Set<T> getElementSet() {
        return Set.copyOf(elements);
    }


}
