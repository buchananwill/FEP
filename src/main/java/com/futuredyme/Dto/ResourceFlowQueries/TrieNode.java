package com.futuredyme.Dto.ResourceFlowQueries;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.TreeMap;

@Getter
public class TrieNode {
    private final Integer taskTypeId;
    private final int taskCount;
    private final Map<Integer, TrieNode> children; // Directly use Long as the key for task type ID
    @Setter
    private ResourceFlowQueryMapRecord query; // Only set at leaf nodes

    public TrieNode(Integer taskTypeIndex, int taskCount) {
        this.taskTypeId = taskTypeIndex;
        this.taskCount = taskCount;
        this.children = new TreeMap<>(); // Use TreeMap for ordered traversal
        this.query = null; // Leaf nodes will have this set
    }
}

