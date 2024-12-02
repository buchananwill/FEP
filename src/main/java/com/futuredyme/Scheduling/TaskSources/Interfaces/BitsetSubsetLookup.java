package com.futuredyme.Scheduling.TaskSources.Interfaces;

import java.util.BitSet;

public interface BitsetSubsetLookup {

    /**
     * Computes the union of the provided BitSet with the subset(s) referenced by the query index.
     *
     * @param current The current BitSet to be modified or combined with.
     * @param query The index identifying the subset(s) to include in the union.
     * @return A new BitSet representing the union of the provided BitSet and the queried subset(s).
     */
    BitSet unionWith(BitSet current, int query);
}
