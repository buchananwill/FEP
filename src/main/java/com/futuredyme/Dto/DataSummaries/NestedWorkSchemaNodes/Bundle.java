package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import java.util.List;
import java.util.Objects;

public final class Bundle implements DeliveryAllocationBase, NodeWithChildren {
    private final List<? extends DeliveryAllocationBase> children;
    private String id;
    public Bundle(
            String id,
            List<? extends DeliveryAllocationBase> children
    ) {
        this.id = id;
        this.children = children;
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
    public String toString() {
        return "Bundle[" +
                "id=" + id + ", " +
                "children=" + children + ']';
    }

}

