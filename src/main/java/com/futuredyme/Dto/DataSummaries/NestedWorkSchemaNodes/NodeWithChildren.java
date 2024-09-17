package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import java.util.List;

public interface NodeWithChildren<C> extends KnowledgeTreeNode {
    List<C> getChildren();

    void normalizePaths(KnowledgeTreeNode parent, Integer i);
}
