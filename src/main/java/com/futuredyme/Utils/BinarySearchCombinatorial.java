package com.futuredyme.Utils;

import com.futuredyme.Data.HungarianAuction.Elements.Assignment;
import com.futuredyme.Data.HungarianAuction.Process.CostMatrixWorkerGroupings;
import com.futuredyme.Development.ReAssignmentManipulations.AssignmentCostLists;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * NOTE: This implementation skips over the case of choosing no elements.
 */
public class BinarySearchCombinatorial<T> {
    private final List<T> elements;

    private long searchCeiling;
    private long bitFlippingPointer = 0;
    private long currentCombination = 0;

    private long bitsMustBeZeroInCurrentPartition = 0;

    public BinarySearchCombinatorial(Set<T> elements) {
        this.elements = List.copyOf(elements);
        searchCeiling = (long) Math.pow(2, elements.size()); // Initial Search ceiling is all elements set to exclusion, i.e. 1 ... 1
        resetFixedZeroBits();
    }

    public boolean hasNextCombination() {
        if (bitsMustBeZeroInCurrentPartition == Long.MAX_VALUE)
            return false;
        return true;
    }

    public Set<T> getNextCombination() {
        if (!hasNextCombination()) return null;
        long nextCombinationBinary = getNextBinaryCombination();
        Set<T> nextCombination = new HashSet<>();
        for (int include = 0; include < elements.size(); include++) {
            if ((nextCombinationBinary & (1 << include)) != 0) nextCombination.add(elements.get(include));
        }
        return nextCombination;
    }

    private long getNextBinaryCombination() {
        if (bitFlippingPointer == 1) {
            searchCeiling = searchCeiling >> 1;
            resetFixedZeroBits();
            currentCombination = 0;
            bitFlippingPointer = searchCeiling;
        } else if (bitFlippingPointer == 0) {
            bitFlippingPointer = searchCeiling;
        }
        bitFlippingPointer = bitFlippingPointer >> 1;
        currentCombination = currentCombination | bitFlippingPointer;
        return currentCombination;
    }

    private void resetFixedZeroBits() {
        bitsMustBeZeroInCurrentPartition = Long.MAX_VALUE - (searchCeiling - 1);
    }

    public Set<T> getElementSet() {
        return Set.copyOf(elements);
    }

    public void setSearchCeiling(long searchCeiling) {
        this.searchCeiling = searchCeiling;
    }

    // Performing tests!
    public static void main(String[] args) {
        CostMatrixWorkerGroupings<Integer> testCostMatrix = AssignmentCostLists.getTestCostMatrix();
        AssignmentCostLists.solveMatrix(testCostMatrix);
        Set<Assignment<Integer>> assignments = testCostMatrix.getAssignments();
        BinarySearchCombinatorial<Assignment<Integer>> testCombinatorial = new BinarySearchCombinatorial<>(assignments);
//        testCombinatorial.setSearchCeiling(25L);
        while (testCombinatorial.hasNextCombination()) {
            System.out.println(testCombinatorial.getNextBinaryCombination());
        }
    }
}
