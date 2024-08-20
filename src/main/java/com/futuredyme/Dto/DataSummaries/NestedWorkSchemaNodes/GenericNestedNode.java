package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

public record GenericNestedNode<T extends DeliveryAllocationBase>(T data, String type) {

    public static GenericNestedNode<?> wrap(DeliveryAllocationBase deliveryAllocationBase) {
        return new GenericNestedNode<>(deliveryAllocationBase, deliveryAllocationBase.getType());
    }
}
