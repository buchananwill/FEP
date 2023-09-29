package com.futuredyme.Utils;

import com.futuredyme.Data.HungarianAuction.Elements.Assignment;
import com.futuredyme.Data.HungarianAuction.Process.CostMatrixWorkerGroupings;
import com.futuredyme.Development.ReAssignmentManipulations.AssignmentCostLists;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * NOTE: This implementation skips over the case of choosing no elements.
 */
public class BinSearchCombAdvanced<T> extends BinarySearchCombinatorial<T>{

    private final Set<Long> avoidSet = new HashSet<>();

    public BinSearchCombAdvanced(Set<T> elements) {
        super(elements);
    }

    // Performing tests!
    public static void main(String[] args) {
        CostMatrixWorkerGroupings<Integer> testCostMatrix = AssignmentCostLists.getTestCostMatrix();
        AssignmentCostLists.solveMatrix(testCostMatrix);
        Set<Assignment<Integer>> assignments = testCostMatrix.getAssignments();
        BinSearchCombAdvanced<Assignment<Integer>> testCombinatorial = new BinSearchCombAdvanced<>(assignments);

        ArrayList<Assignment<Integer>> assignmentsAsList = new ArrayList<>(assignments);
        assignmentsAsList.remove(0);
        assignmentsAsList.remove(0);
        assignmentsAsList.remove(0);

        testCombinatorial.addAvoidSet(new HashSet<>(assignmentsAsList));

        while (testCombinatorial.hasNext()) {
            System.out.println(testCombinatorial.getNext());
        }

    }

    @Override
    public Set<T> getNext() {
        if (!hasNext()) return new HashSet<>();
        long nextCombinationBinary = combinatorialGenerator.getNext();
        while (nextContainsIgnoreSubset(nextCombinationBinary)) {
            if (!hasNext()) return new HashSet<>();
            nextCombinationBinary = combinatorialGenerator.getNext();
        }

        return this.convertBinaryToSet(nextCombinationBinary);
    }

    private boolean nextContainsIgnoreSubset(long nextCombinationBinary) {
        for (Long subsetToAvoid : avoidSet) {
            if ((nextCombinationBinary & subsetToAvoid) == subsetToAvoid) return true;
        }
        return false;
    }

    public void addAvoidSet(Set<T> elementSetToAvoid) {
        long binarySetExpression = 0;
        for (T element : elementSetToAvoid) {
            long indexOf = elements.indexOf(element);
            if (indexOf < 0) throw new IllegalArgumentException("Element: " + element + " not contained in this combinatorial.");
            binarySetExpression = binarySetExpression | (1L << indexOf);
        }
        avoidSet.add(binarySetExpression);
    }


}
