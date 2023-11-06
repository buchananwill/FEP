package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.util.Objects;
import java.util.UUID;

@SchedulingLogic.Assumption("Current usage depends on shared tokens being for cycles with exactly the same number of span allocations.")
@Entity
public final class CategoryBandwidthToken {

    @Id
    private UUID uuid;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private ServiceProductCategory serviceProductCategory;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private ServiceProductGroup serviceProductGroup;
    private Integer value;

    public CategoryBandwidthToken(UUID uuid, ServiceProductCategory serviceProductCategory, ServiceProductGroup serviceProductGroup, Integer value) {
        this.uuid = uuid;
        this.serviceProductCategory = serviceProductCategory;
        this.serviceProductGroup = serviceProductGroup;
        this.value = value;
    }

    public CategoryBandwidthToken() {
    }

    public UUID getUuid() {
        return uuid;
    }

    public ServiceProductCategory getServiceProductCategory() {
        return serviceProductCategory;
    }

    public ServiceProductGroup getServiceProductGroup() {
        return serviceProductGroup;
    }

    public Integer getValue() {
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (CategoryBandwidthToken) obj;
        return Objects.equals(this.uuid, that.uuid) &&
                Objects.equals(this.serviceProductCategory, that.serviceProductCategory) &&
                Objects.equals(this.serviceProductGroup, that.serviceProductGroup) &&
                Objects.equals(this.value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid, serviceProductCategory, serviceProductGroup, value);
    }

    @Override
    public String toString() {
        return "CategoryBandwidthToken[" +
                "uuid=" + uuid + ", " +
                "serviceProductCategory=" + serviceProductCategory + ", " +
                "serviceProductGroup=" + serviceProductGroup + ", " +
                "value=" + value + ']';
    }

}
