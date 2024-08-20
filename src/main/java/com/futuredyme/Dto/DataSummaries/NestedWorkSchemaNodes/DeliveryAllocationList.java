package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;


import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class DeliveryAllocationList implements DeliveryAllocationBase, NodeWithChildren {
    private final List<DeliveryAllocationLeaf> children;
    private String id;
    public DeliveryAllocationList(
            String id,
            List<DeliveryAllocationLeaf> children
    ) {
        this.id = id;
        this.children = children;
    }

    public static DeliveryAllocationList extract(List<DeliveryAllocationLeaf> deliveryAllocationLeaves) {
        return new DeliveryAllocationList(UUID.randomUUID().toString(), deliveryAllocationLeaves);
    }

    public void setId(String id) {
        this.id = id;
        new ChildIdUpdater(this);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getType() {
        return "leafList";
    }

    public List<DeliveryAllocationLeaf> getChildren() {
        return children;
    }



    @Override
    public String toString() {
        return "DeliveryAllocationList[" +
                "id=" + id + ", " +
                "children=" + children + ']';
    }

}

