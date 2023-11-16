package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import jakarta.persistence.*;

import java.util.Objects;
import java.util.UUID;

@SchedulingLogic.Assumption("Current usage depends on shared tokens being for cycles with exactly the same number of span allocations.")
@Entity
public final class CategoryBandwidthToken {

    @Id
    private UUID id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private ServiceProductCategory subjectProductCategory;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private ServiceProductCategory yearGroupProductCategory;
    private Integer value;

    public CategoryBandwidthToken(UUID id, ServiceProductCategory subjectProductCategory, ServiceProductCategory yearGroupProductCategory, Integer value) {
        this.id = id;
        this.subjectProductCategory = subjectProductCategory;
        this.yearGroupProductCategory = yearGroupProductCategory;
        this.value = value;
    }

    public CategoryBandwidthToken() {
    }

    public UUID getId() {
        return id;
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
        return Objects.equals(this.getId(), that.getId()) &&
                Objects.equals(this.getSubjectProductCategory(), that.getSubjectProductCategory()) &&
                Objects.equals(this.getYearGroupProductCategory(), that.getYearGroupProductCategory()) &&
                Objects.equals(this.getValue(), that.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, subjectProductCategory, yearGroupProductCategory, value);
    }

    @Override
    public String toString() {
        return "CategoryBandwidthToken[" +
                "uuid=" + id + ", " +
                "serviceProductCategory=" + subjectProductCategory + ", " +
                "serviceProductGroup=" + yearGroupProductCategory + ", " +
                "value=" + value + ']';
    }

}
