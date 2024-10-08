package com.futuredyme.Dto.ResourceFlowQueries;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.TreeMap;

@Getter
public class TrieNode {
    private final Long taskTypeId;
    private final int taskCount;
    private final Map<Long, TrieNode> children; // Directly use Long as the key for task type ID
    @Setter
    private ResourceFlowQuery query; // Only set at leaf nodes

    public TrieNode(Long taskTypeId, int taskCount) {
        this.taskTypeId = taskTypeId;
        this.taskCount = taskCount;
        this.children = new TreeMap<>(); // Use TreeMap for ordered traversal
        this.query = null; // Leaf nodes will have this set
    }
}

