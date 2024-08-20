package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

public record GenericNestedNode<T extends DeliveryAllocationBase>(T data, String type) {

}
