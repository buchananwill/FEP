package com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes;


import javax.annotation.Nullable;
import java.util.Objects;

public final class DeliveryAllocationLeaf implements DeliveryAllocationBase {
    private final int size;
    private String id;

    @Nullable
    public StartTime getStartTime() {
        return startTime;
    }

    @Nullable
    private final StartTime startTime;
    public DeliveryAllocationLeaf(
            String id,
            int size, StartTime startTime
    ) {
        this.id = id;
        this.size = size;
        this.startTime = startTime;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String getId() {
        return id;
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
        return Objects.hash(id, size);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (DeliveryAllocationLeaf) obj;
        return Objects.equals(this.id, that.id) &&
                this.size == that.size;
    }

    @Override
    public String toString() {
        return "DeliveryAllocationLeaf[" +
                "id=" + id + ", " +
                "size=" + size + ']';
    }

    public boolean hasStartTime() {
        return startTime != null;
    }
}
