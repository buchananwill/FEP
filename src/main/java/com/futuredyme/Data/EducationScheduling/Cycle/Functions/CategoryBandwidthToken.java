package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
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
    private ServiceProductCategory subjectProductCategory;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private ServiceProductCategory yearGroupProductCategory;
    private Integer value;

    public CategoryBandwidthToken(UUID uuid, ServiceProductCategory subjectProductCategory, ServiceProductCategory yearGroupProductCategory, Integer value) {
        this.uuid = uuid;
        this.subjectProductCategory = subjectProductCategory;
        this.yearGroupProductCategory = yearGroupProductCategory;
        this.value = value;
    }

    public CategoryBandwidthToken() {
    }

    public UUID getUuid() {
        return uuid;
    }

    public ServiceProductCategory getSubjectProductCategory() {
        return subjectProductCategory;
    }

    public ServiceProductCategory getYearGroupProductCategory() {
        return yearGroupProductCategory;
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
                Objects.equals(this.subjectProductCategory, that.subjectProductCategory) &&
                Objects.equals(this.yearGroupProductCategory, that.yearGroupProductCategory) &&
                Objects.equals(this.value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid, subjectProductCategory, yearGroupProductCategory, value);
    }

    @Override
    public String toString() {
        return "CategoryBandwidthToken[" +
                "uuid=" + uuid + ", " +
                "serviceProductCategory=" + subjectProductCategory + ", " +
                "serviceProductGroup=" + yearGroupProductCategory + ", " +
                "value=" + value + ']';
    }

}
