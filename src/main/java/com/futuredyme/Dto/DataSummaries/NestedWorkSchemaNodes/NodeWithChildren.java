package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import java.util.List;

public interface NodeWithChildren extends DeliveryAllocationBase {
    List<? extends DeliveryAllocationBase> getChildren();

    void normalizeIds(DeliveryAllocationBase parent, Integer i);
}
