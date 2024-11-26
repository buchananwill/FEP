package com.futuredyme.Dto.ResourceFlowQueries;

import java.util.Map;

public class WorkTaskTypeTrie {
    private final TrieNode root;

    public WorkTaskTypeTrie() {
        this.root = new TrieNode(null, 0); // Root node has no taskTypeId or count
    }

    // Method to insert a new unviable query into the Trie
    public void insert(ResourceFlowQuery query) {
        Map<Integer, Integer> taskItems = query.workTaskTypeIndexToLoadMap();
        TrieNode currentNode = root;

        for (Map.Entry<Integer, Integer> entry : taskItems.entrySet()) {
            Integer taskTypeIndex = entry.getKey();
            int taskCount = entry.getValue();

            // If the child node for the taskTypeId doesn't exist, create it, and move to it.
            currentNode = currentNode.getChildren().computeIfAbsent(taskTypeIndex, k -> new TrieNode(taskTypeIndex, taskCount));
        }

        // At the leaf node, set the query representation of this query
        currentNode.setQuery(query);
    }

    // Method to check if there exists a subset of the given query in the Trie
    public boolean containsSubset(ResourceFlowQuery query) {
        return containsSubsetRecursive(root, query, 0);
    }

    // Recursive helper method for subset check
    private boolean containsSubsetRecursive(TrieNode currentNode, ResourceFlowQuery query, int depth) {
        // If we reach a leaf node with a stored query, confirm the superset condition
        if (currentNode.getQuery() != null) {
            return true; // Found a subset match
        }

        // Continue traversal for intermediate nodes
        for (Map.Entry<Integer, TrieNode> entry : currentNode.getChildren().entrySet()) {
            Integer taskTypeId = entry.getKey();
            TrieNode childNode = entry.getValue();
            int queryTaskCount = query.workTaskTypeIndexToLoadMap().getOrDefault(taskTypeId, 0); // Get count from the query map

            // Only proceed if the current query has at least the count required for the child node
            if (queryTaskCount >= childNode.getTaskCount()) {
                if (containsSubsetRecursive(childNode, query, depth + 1)) {
                    return true;
                }
            }
        }

        return false; // No subset match found
    }
}
