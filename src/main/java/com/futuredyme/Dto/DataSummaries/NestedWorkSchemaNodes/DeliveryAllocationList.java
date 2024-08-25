package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;


import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

public final class DeliveryAllocationList implements DeliveryAllocationBase, NodeWithChildren {
    private final List<DeliveryAllocationLeaf> children;
    private String path;
    public DeliveryAllocationList(
            String path,
            List<DeliveryAllocationLeaf> children
    ) {
        this.path = path;
        this.children = children;
    }

    public static DeliveryAllocationList extract(List<DeliveryAllocationLeaf> deliveryAllocationLeaves) {
        return new DeliveryAllocationList(UUID.randomUUID().toString(), deliveryAllocationLeaves);
    }

    public void setPath(String path) {
        this.path = path;
        new ChildIdUpdater(this);
    }

    @Override
    public String getPath() {
        return path;
    }

    @Override
    public String getType() {
        return "leafList";
    }

    public List<DeliveryAllocationLeaf> getChildren() {
        return children;
    }

    @Override
    public void normalizePaths(DeliveryAllocationBase parent, Integer i) {
        if (parent != null) {
            setPath(parent.getPath() +"/"+ (children.isEmpty() ? 0 : children.get(0).getSize()));
        }
        for (int j = 0; j < children.size(); j++) {
            DeliveryAllocationLeaf child = children.get(j);
            child.setPath(this.path +"/"+ j);
        }
    }


    @Override
    public String toString() {
        return "DeliveryAllocationList[" +
                "id=" + path + ", " +
                "children=" + children + ']';
    }

    public DeliveryAllocationDto toDeliveryAllocationDto() {
        return new DeliveryAllocationDto(
                null,
                children.stream().findAny().map(DeliveryAllocationLeaf::getSize).orElse(0),
                children.size(),
                null,
                null
        );
    }

    public Stream<DeliveryAllocationLeaf> stream() {
        return children.stream();
    }
}

