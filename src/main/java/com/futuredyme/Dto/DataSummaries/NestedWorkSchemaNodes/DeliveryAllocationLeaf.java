package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;


import javax.annotation.Nullable;
import java.util.Objects;

public final class DeliveryAllocationLeaf implements KnowledgeTreeNode {
    private final int size;
    private String path;

    @Nullable
    public StartTime getStartTime() {
        return startTime;
    }

    @Nullable
    private final StartTime startTime;

    public DeliveryAllocationLeaf(
            String path,
            int size, @Nullable StartTime startTime
    ) {
        this.path = path;
        this.size = size;
        this.startTime = startTime;
    }

    public void setPath(String path) {
        this.path = path;
    }

    @Override
    public String getPath() {
        return path;
    }

    @Override
    public String getType() {
        return "leaf";
    }

    public int getSize() {
        return size;
    }

    @Override
    public int hashCode() {
        return Objects.hash(path, size);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (DeliveryAllocationLeaf) obj;
        return Objects.equals(this.path, that.path) &&
                this.size == that.size;
    }

    @Override
    public String toString() {
        return "DeliveryAllocationLeaf[" +
                "id=" + path + ", " +
                "size=" + size + ']';
    }

    public boolean hasStartTime() {
        return startTime != null;
    }
}
