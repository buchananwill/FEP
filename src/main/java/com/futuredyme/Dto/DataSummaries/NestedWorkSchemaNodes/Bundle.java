package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;

import java.util.List;
import java.util.Objects;

public final class Bundle implements DeliveryAllocationBase {
    private final List<KnowledgeDomainGroup> children;
    private String id;
    public Bundle(
            String id,
            List<KnowledgeDomainGroup> children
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
    }

    @Override
    public String getType() {
        return "bundle";
    }

    public List<KnowledgeDomainGroup> children() {
        return children;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, children);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Bundle) obj;
        return Objects.equals(this.id, that.id) &&
                Objects.equals(this.children, that.children);
    }

    @Override
    public String toString() {
        return "Bundle[" +
                "id=" + id + ", " +
                "children=" + children + ']';
    }

}

