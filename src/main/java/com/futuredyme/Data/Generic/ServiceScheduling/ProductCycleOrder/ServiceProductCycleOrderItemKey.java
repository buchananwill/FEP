package com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleOrder;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * REMOVE CLASS: Replace with unique constraint over ServiceProductCycleSchemaOrder and ServiceProductCycleSchema
 * */
public class ServiceProductCycleOrderItemKey implements Serializable {

    private UUID serviceProductCycleOrder;
    private UUID serviceProductCycleSchema;

    public ServiceProductCycleOrderItemKey() {
    }

    public UUID getServiceProductCycleOrder() {
        return serviceProductCycleOrder;
    }

    public void setServiceProductCycleOrder(UUID electiveRankingId) {
        this.serviceProductCycleOrder = electiveRankingId;
    }

    public UUID getServiceProductCycleSchema() {
        return serviceProductCycleSchema;
    }

    public void setServiceProductCycleSchema(UUID courseId) {
        this.serviceProductCycleSchema = courseId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCycleOrderItemKey that)) return false;
        return Objects.equals(serviceProductCycleOrder, that.serviceProductCycleOrder) && Objects.equals(serviceProductCycleSchema, that.serviceProductCycleSchema);
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceProductCycleOrder, serviceProductCycleSchema);
    }
}
