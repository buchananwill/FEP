package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import java.util.List;

public class ChildIdUpdater {

    private final NodeWithChildren parent;

    public ChildIdUpdater(NodeWithChildren parent) {
        this.parent = parent;
        updateChildrenId();
    }

    private void updateChildrenId() {
        List<? extends DeliveryAllocationBase> children = parent.getChildren();
        String id = parent.getPath();
        for (int i = 0; i < children.size(); i++) {
                children.get(i).setPath(id + "/" + i);
            }

    }
}
