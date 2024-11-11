package com.futuredyme.Dto.ResourceFlowQueries;

import java.util.Map;

public class WorkTaskTypeTrie {
    private final TrieNode root;

    public WorkTaskTypeTrie() {
        this.root = new TrieNode(null, 0); // Root node has no taskTypeId or count
    }

    // Method to insert a new unviable query into the Trie
    public void insert(ResourceFlowQuery query) {
        Map<Long, Integer> taskItems = query.workTaskTypeIdToLoadMap();
        TrieNode currentNode = root;

        for (Map.Entry<Long, Integer> entry : taskItems.entrySet()) {
            Long taskTypeId = entry.getKey();
            int taskCount = entry.getValue();

            // If the child node for the taskTypeId doesn't exist, create it, and move to it.
            currentNode = currentNode.getChildren().computeIfAbsent(taskTypeId, k -> new TrieNode(taskTypeId, taskCount));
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
        for (Map.Entry<Long, TrieNode> entry : currentNode.getChildren().entrySet()) {
            Long taskTypeId = entry.getKey();
            TrieNode childNode = entry.getValue();
            int queryTaskCount = query.workTaskTypeIdToLoadMap().getOrDefault(taskTypeId, 0); // Get count from the query map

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
