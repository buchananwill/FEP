package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

public record GenericNestedNode<T extends DeliveryAllocationBase>(T data, String type) {

    public static <T extends DeliveryAllocationBase> GenericNestedNode<T> wrap(T deliveryAllocationBase) {
        return new GenericNestedNode<>(deliveryAllocationBase, deliveryAllocationBase.getType());
    }
}
