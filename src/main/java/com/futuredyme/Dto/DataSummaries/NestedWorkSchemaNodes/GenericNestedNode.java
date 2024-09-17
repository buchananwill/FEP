package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

public record GenericNestedNode<T extends KnowledgeTreeNode>(T data, String type) {

    public static <T extends KnowledgeTreeNode> GenericNestedNode<T> wrap(T knowledgeTreeNode) {
        return new GenericNestedNode<>(knowledgeTreeNode, knowledgeTreeNode.getType());
    }
}
