package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import java.util.List;

public final class Bundle implements DeliveryAllocationBase, NodeWithChildren {
    private final List<KnowledgeDomainGroup> children;

    public String getName() {
        return name;
    }

    private final String name;
    private String id;
    public Bundle(
            String id,
            List<KnowledgeDomainGroup> children, String name
    ) {
        this.id = id;
        this.children = children;
        this.name = name;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public void setId(String id) {
        this.id = id;
        new ChildIdUpdater(this);
    }

    @Override
    public String getType() {
        return "bundle";
    }

    public List<? extends DeliveryAllocationBase> getChildren() {
        return children;
    }

    @Override
    public void normalizeIds(DeliveryAllocationBase parent, Integer i) {
        if (parent != null) {
            setId(parent.getId() +":"+ i);
        }
        for (int j = 0; j < children.size(); j++) {
            KnowledgeDomainGroup child = children.get(j);
            child.normalizeIds(this, j);
        }
    }


    @Override
    public String toString() {
        return "Bundle[" +
                "id=" + id + ", " +
                "children=" + children + ']';
    }

}

