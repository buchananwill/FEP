package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import java.util.List;

public interface NodeWithChildren extends DeliveryAllocationBase {
    List<? extends DeliveryAllocationBase> getChildren();

    void normalizePaths(DeliveryAllocationBase parent, Integer i);
}
