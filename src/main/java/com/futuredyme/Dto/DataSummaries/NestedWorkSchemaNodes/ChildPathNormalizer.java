package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import java.util.List;

public class ChildPathNormalizer {

    private final NodeWithChildren<? extends KnowledgeTreeNode> parent;

    public ChildPathNormalizer(NodeWithChildren<? extends KnowledgeTreeNode> parent) {
        this.parent = parent;
        updateChildrenPaths();
    }

    private void updateChildrenPaths() {
        List<? extends KnowledgeTreeNode> children = parent.getChildren();
        String path = parent.getPath();
        for (int i = 0; i < children.size(); i++) {
            KnowledgeTreeNode knowledgeTreeNode = children.get(i);
            if (knowledgeTreeNode instanceof NodeWithChildren<?> nestedParent) {
                nestedParent.normalizePaths(parent, i);
            } else {
                knowledgeTreeNode.setPath(path + "/" + i);
            }
        }
    }

}
