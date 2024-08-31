package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import java.util.List;

public class ChildPathNormalizer {

    private final NodeWithChildren parent;

    public ChildPathNormalizer(NodeWithChildren parent) {
        this.parent = parent;
        updateChildrenPaths();
    }

    private void updateChildrenPaths() {
        List<? extends DeliveryAllocationBase> children = parent.getChildren();
        String path = parent.getPath();
        for (int i = 0; i < children.size(); i++) {
            DeliveryAllocationBase deliveryAllocationBase = children.get(i);
            if (deliveryAllocationBase instanceof NodeWithChildren nestedParent) {
                nestedParent.normalizePaths(parent, i);
            } else {
                deliveryAllocationBase.setPath(path + "/" + i);
            }
        }
    }

}
