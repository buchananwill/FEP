package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import org.apache.poi.ss.formula.functions.T;

import java.util.List;

public final class Bundle<T extends KnowledgeTreeNode> implements KnowledgeTreeNode, NodeWithChildren<KnowledgeDomainGroup<T>> {
    private final List<KnowledgeDomainGroup<T>> children;
    private final String name;
    private String id;
    public Bundle(
            String id,
            List<KnowledgeDomainGroup<T>> children, String name
    ) {
        this.id = id;
        this.children = children;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String getPath() {
        return id;
    }

    @Override
    public void setPath(String path) {
        this.id = path;
        new ChildPathNormalizer(this);
    }

    @Override
    public String getType() {
        return "bundle";
    }

    public List<KnowledgeDomainGroup<T>> getChildren() {
        return children;
    }

    @Override
    public void normalizePaths(KnowledgeTreeNode parent, Integer i) {
        if (parent != null) {
            setPath(parent.getPath() +"/"+ i);
        }
        for (int j = 0; j < children.size(); j++) {
            KnowledgeDomainGroup<T> child = children.get(j);
            child.normalizePaths(this, j);
        }
    }


    @Override
    public String toString() {
        return "Bundle[" +
                "id=" + id + ", " +
                "children=" + children + ']';
    }

}

