package com.futuredyme.Data.Specific.Education;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * REMOVE CLASS: Replace with unique constraint over ServiceProductCycleSchemaOrder and ServiceProductCycleSchema
 * */
public class ElectiveKey implements Serializable {

    private UUID electiveRanking;
    private UUID serviceProductCycleSchema;

    public ElectiveKey() {
    }

    public UUID getElectiveRanking() {
        return electiveRanking;
    }

    public void setElectiveRanking(UUID electiveRankingId) {
        this.electiveRanking = electiveRankingId;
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
        if (!(o instanceof ElectiveKey that)) return false;
        return Objects.equals(electiveRanking, that.electiveRanking) && Objects.equals(serviceProductCycleSchema, that.serviceProductCycleSchema);
    }

    @Override
    public int hashCode() {
        return Objects.hash(electiveRanking, serviceProductCycleSchema);
    }
}
