package com.futuredyme.Dto.ResourceFlowQueries;

import com.futuredyme.Utils.HashUtils;
import lombok.Getter;

import java.util.*;

@Getter
public class BitSetResourceFlowQuery {
    private final BitSet taskBitSet;  // Represents the presence of task types
    private final int[] taskCounts;   // Represents the count of each task type
    private final TreeMap<Long, Integer> items;

    public BitSetResourceFlowQuery(Map<Long, Integer> items) {
        TreeMap<Long, Integer> normalizedItemMap = new TreeMap<>(Comparator.comparing(Long::longValue));
        normalizedItemMap.putAll(items);
        this.items = normalizedItemMap;
        this.taskBitSet = new BitSet(this.items.size());
        this.taskCounts = new int[this.items.size()];

        // Populate the BitSet and count array based on the items in the query
        for (Map.Entry<Long, Integer> entry : this.items.entrySet()) {
            int taskIndex = getTaskIndex(entry.getKey()); // Use MurmurHash3 for better distribution
            int count = entry.getValue();
            taskBitSet.set(taskIndex); // Set the bit for this task type
            taskCounts[taskIndex] = count; // Store the count of this task type
        }
    }

    protected static int getTaskIndex(Long longId) {
        return HashUtils.murmurHash3(longId);
    }

    public boolean isSupersetOf(BitSetResourceFlowQuery other) {
        BitSet otherBitSet = other.getTaskBitSet();
        int[] otherCounts = other.getTaskCounts();

        // Check if this query contains all the tasks in the other query using the BitSet
        BitSet cloneBitSet = (BitSet) this.taskBitSet.clone();
        cloneBitSet.and(otherBitSet); // Perform bitwise AND operation

        if (!cloneBitSet.equals(otherBitSet)) {
            return false; // If the result doesn't match the other BitSet, it's not a superset
        }

        // Check if the task counts are greater than or equal to the other query's task counts
        for (int i = 0; i < otherCounts.length; i++) {
            if (otherCounts[i] > 0 && this.taskCounts[i] < otherCounts[i]) {
                return false; // Not a superset if any count is less than the other query's count
            }
        }
        return true; // This query is a superset of the other query
    }

}
